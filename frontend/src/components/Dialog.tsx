import { createContext, useCallback, useContext, useEffect, useRef, useState, type ReactNode } from 'react';
import { createPortal } from 'react-dom';

import { usePreferences } from '../preferences/Preferences';
import type { Pair } from '../text/language';
import { useMessages } from './Messages';
import { DELAY_LOADING, DELAY_STILL_WORKING, DURATION_EXIT } from '../timing';

export interface DialogRequest {
    title: Pair;
    body?: Pair;
    confirm: Pair;
    cancel: Pair;
    waiting?: Pair;
    stillWaiting?: Pair;
    action?(): Promise<unknown>;
}

export type DialogAnswer = { confirmed: false } | { confirmed: true; failure?: unknown };

type Ask = (request: DialogRequest) => Promise<DialogAnswer>;
const DialogContext = createContext<Ask | null>(null);

interface Open extends DialogRequest {
    resolve(answer: DialogAnswer): void;
}

export function DialogProvider({ children }: { children: ReactNode }) {
    const [open, setOpen] = useState<Open | null>(null);
    const ask = useCallback<Ask>((request) => new Promise((resolve) => setOpen({ ...request, resolve })), []);
    return (
        <DialogContext.Provider value={ask}>
            {children}
            {open && <DialogBox key={String(open.title)} request={open} onDone={() => setOpen(null)} />}
        </DialogContext.Provider>
    );
}

export function useDialog(): Ask {
    const ask = useContext(DialogContext);
    if (!ask) throw new Error('useDialog needs a DialogProvider');
    return ask;
}

function DialogBox({ request, onDone }: { request: Open; onDone(): void }) {
    const { t } = usePreferences();
    const { announce, silence } = useMessages();
    const [shown, setShown] = useState(false);
    const [leaving, setLeaving] = useState(false);
    const [stage, setStage] = useState<0 | 1 | 2 | 3>(0);
    const confirm = useRef<HTMLButtonElement>(null);
    const cancel = useRef<HTMLButtonElement>(null);
    const before = useRef<Element | null>(document.activeElement);
    const busy = stage > 0;

    const close = useCallback(
        (answer: DialogAnswer) => {
            setLeaving(true);
            (before.current as HTMLElement | null)?.focus?.({ preventScroll: true });
            request.resolve(answer);
            setTimeout(onDone, DURATION_EXIT);
        },
        [onDone, request],
    );

    useEffect(() => {
        const frame = requestAnimationFrame(() => setShown(true));
        cancel.current?.focus();
        return () => cancelAnimationFrame(frame);
    }, []);

    useEffect(() => {
        const onKey = (event: KeyboardEvent) => {
            if (event.key === 'Escape' && !busy) {
                event.preventDefault();
                close({ confirmed: false });
            }
            if (event.key === 'Tab') {
                event.preventDefault();
                const order = [confirm.current, cancel.current];
                const at = order.indexOf(document.activeElement as HTMLButtonElement);
                order[(at + (event.shiftKey ? -1 : 1) + 2) % 2]?.focus();
            }
        };
        document.addEventListener('keydown', onKey, true);
        return () => document.removeEventListener('keydown', onKey, true);
    }, [busy, close]);

    const run = async () => {
        if (busy) return;
        if (!request.action) return close({ confirmed: true });
        setStage(1);
        const spoken = (text: Pair): Pair => [`${text[0]}…`, `${text[1]}…`];
        const loading = setTimeout(() => {
            setStage(2);
            announce(spoken(request.waiting ?? request.confirm));
        }, DELAY_LOADING);
        const still = setTimeout(() => {
            setStage(3);
            announce(spoken(request.stillWaiting ?? request.confirm));
        }, DELAY_STILL_WORKING);
        try {
            await request.action();
            close({ confirmed: true });
        } catch (failure) {
            close({ confirmed: true, failure });
        } finally {
            clearTimeout(loading);
            clearTimeout(still);
            silence();
        }
    };

    const texts: Pair[] = [request.confirm, request.waiting ?? request.confirm, request.stillWaiting ?? request.confirm];
    const showing = stage === 0 ? 0 : stage - 1;
    return createPortal(
        <div className={`backdrop${shown && !leaving ? ' in' : ''}${leaving ? ' out' : ''}`}>
            <div className="dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
                <h2 id="dialog-title">{t(request.title)}</h2>
                {request.body && <p>{t(request.body)}</p>}
                <div className="actions">
                    <button ref={confirm} type="button" className="btn" aria-disabled={busy || undefined} onClick={run}>
                        <span className="btn-texts">
                            {texts.map((text, k) => (
                                <span key={k} className="btn-text" aria-hidden={k !== showing || undefined} data-shown={k === showing || undefined}>
                                    {t(text)}
                                    {k > 0 && (
                                        <span className="dots" aria-hidden="true">
                                            <i>.</i>
                                            <i>.</i>
                                            <i>.</i>
                                        </span>
                                    )}
                                </span>
                            ))}
                        </span>
                    </button>
                    <button ref={cancel} type="button" className="btn primary" aria-disabled={busy || undefined} onClick={() => !busy && close({ confirmed: false })}>
                        {t(request.cancel)}
                    </button>
                </div>
            </div>
        </div>,
        document.body,
    );
}
