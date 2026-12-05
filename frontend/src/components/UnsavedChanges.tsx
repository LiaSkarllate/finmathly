import { createContext, useCallback, useContext, useEffect, useMemo, useRef, type ReactNode } from 'react';
import { useBlocker } from 'react-router-dom';

import { DISCARD } from '../text/components';
import { useDialog } from './Dialog';

interface Guard {
    setDirty(dirty: boolean): void;
    confirmLeave(): Promise<boolean>;
}

const GuardContext = createContext<Guard | null>(null);

export function UnsavedChangesGuard({ children }: { children: ReactNode }) {
    const ask = useDialog();
    const dirty = useRef(false);
    const blocker = useBlocker(({ currentLocation, nextLocation }) => dirty.current && currentLocation.pathname !== nextLocation.pathname);

    useEffect(() => {
        if (blocker.state !== 'blocked') return;
        ask(DISCARD).then((answer) => {
            if (answer.confirmed) {
                dirty.current = false;
                blocker.proceed();
            } else blocker.reset();
        });
    }, [blocker, ask]);

    useEffect(() => {
        const onUnload = (event: BeforeUnloadEvent) => {
            if (!dirty.current) return;
            event.preventDefault();
            event.returnValue = '';
        };
        addEventListener('beforeunload', onUnload);
        return () => removeEventListener('beforeunload', onUnload);
    }, []);

    const confirmLeave = useCallback(async () => {
        if (!dirty.current) return true;
        const answer = await ask(DISCARD);
        if (answer.confirmed) dirty.current = false;
        return answer.confirmed;
    }, [ask]);

    const guard = useMemo<Guard>(() => ({ setDirty: (value) => (dirty.current = value), confirmLeave }), [confirmLeave]);
    return <GuardContext.Provider value={guard}>{children}</GuardContext.Provider>;
}

export function useGuard(): Guard {
    const guard = useContext(GuardContext);
    if (!guard) throw new Error('useGuard needs an UnsavedChangesGuard');
    return guard;
}

export function useUnsavedChanges(dirty: boolean) {
    const { setDirty } = useGuard();
    useEffect(() => {
        setDirty(dirty);
    }, [dirty, setDirty]);
    useEffect(
        () => () => {
            setDirty(false);
        },
        [setDirty],
    );
}
