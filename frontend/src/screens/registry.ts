import { useCallback, useEffect, useRef, useState } from 'react';

import { registryServiceApi } from '../api';
import { call } from '../api/call';
import type { CallFailure, Page } from '../api/types';
import { heightOfMain } from '../components/Layout';
import { useMessages } from '../components/Messages';
import type { Pair } from '../text/language';
import { OPTIONS_NOT_LOADED, readFailureText, RELOAD } from '../text/registry';
import { rememberCodes } from './codes';

export async function allPages<T>(read: (after: string | null) => Promise<Page<T>>): Promise<T[]> {
    const all: T[] = [];
    let after: string | null = null;
    do {
        const page: Page<T> = await call(() => read(after));
        all.push(...page.items);
        after = page.next;
    } while (after);
    return all;
}

export type Options<T> = T[] | 'loading' | 'failed';

export const listed = <T,>(options: Options<T>): T[] => (Array.isArray(options) ? options : []);

function useOptions<T>(read: (after: string | null) => Promise<Page<T>>, what: Pair): Options<T> {
    const messages = useMessages();
    const [options, setOptions] = useState<Options<T>>('loading');
    const latest = useRef({ read, what, messages });
    latest.current = { read, what, messages };

    useEffect(() => {
        let current = true;
        allPages((after) => latest.current.read(after)).then(
            (all) => current && setOptions(all),
            (failure: CallFailure) => {
                if (!current) return;
                setOptions('failed');
                const name = latest.current.what;
                latest.current.messages.show({ level: 'error', text: (language) => readFailureText(name, failure, RELOAD, language) });
            },
        );
        return () => {
            current = false;
        };
    }, []);

    return options;
}

export const useModalities = () => useOptions((after) => registryServiceApi.listModalities({ after }), OPTIONS_NOT_LOADED.modalities);
export const useIndexes = () => useOptions((after) => registryServiceApi.listIndexes({ after }), OPTIONS_NOT_LOADED.indexes);

export const isLocked = (failure: CallFailure) => failure.kind === 'problem' && failure.problem.type === '/problems/locked';
export const isConflict = (failure: CallFailure) => failure.kind === 'problem' && failure.problem.type === '/problems/version-conflict';
export const mayHaveHappened = (failure: CallFailure) => failure.kind === 'failed' || failure.kind === 'server' || failure.kind === 'timeout';
export const takenId = (failure: CallFailure, field: 'securityId' | 'modalityId' | 'indexId') =>
    failure.kind === 'problem' && failure.problem.type === '/problems/code-taken' && typeof failure.problem[field] === 'string' ? (failure.problem[field] as string) : null;

export type Loaded<T> = { state: 'loading' } | { state: 'missing' } | { state: 'failed' } | { state: 'ready'; record: T };

export function useRecord<T>(id: string | undefined, read: (id: string) => Promise<T>, what: Pair) {
    const messages = useMessages();
    const [loaded, setLoaded] = useState<Loaded<T>>(id ? { state: 'loading' } : { state: 'missing' });
    const [round, setRound] = useState(0);
    const [held, setHeld] = useState<number>();
    const latest = useRef({ read, what, messages });
    latest.current = { read, what, messages };

    useEffect(() => {
        if (!id) return;
        let current = true;
        setLoaded({ state: 'loading' });
        call(() => latest.current.read(id)).then(
            (record) => {
                if (!current) return;
                if (typeof record === 'object' && record && 'id' in record && 'code' in record) rememberCodes([record as { id: string; code: string }]);
                setLoaded({ state: 'ready', record });
            },
            (failure: CallFailure) => {
                if (!current) return;
                if (failure.kind === 'problem' && failure.problem.status === 404) return setLoaded({ state: 'missing' });
                setLoaded({ state: 'failed' });
                const name = latest.current.what;
                latest.current.messages.show({ level: 'error', text: (language) => readFailureText(name, failure, RELOAD, language) });
            },
        );
        return () => {
            current = false;
        };
    }, [id, round]);

    const reload = useCallback(() => {
        setHeld(undefined);
        setRound((value) => value + 1);
    }, []);
    const saved = useCallback(() => {
        setHeld(heightOfMain());
        setRound((value) => value + 1);
    }, []);
    return { loaded, reload, saved, held, round };
}

export type Pending<T> = { state: 'loading' } | { state: 'ready'; value: T } | { state: 'failed' };

export function usePending<T>(key: string | undefined, read: () => Promise<T>, what: Pair): Pending<T> {
    const messages = useMessages();
    const [pending, setPending] = useState<Pending<T>>({ state: 'loading' });
    const latest = useRef({ read, what, messages });
    latest.current = { read, what, messages };

    useEffect(() => {
        if (!key) return;
        let current = true;
        setPending({ state: 'loading' });
        call(() => latest.current.read()).then(
            (value) => current && setPending({ state: 'ready', value }),
            (failure: CallFailure) => {
                if (!current) return;
                setPending({ state: 'failed' });
                if (failure.kind === 'problem' && failure.problem.status === 404) return;
                const name = latest.current.what;
                latest.current.messages.show({ level: 'error', text: (language) => readFailureText(name, failure, RELOAD, language) });
            },
        );
        return () => {
            current = false;
        };
    }, [key]);

    return pending;
}
