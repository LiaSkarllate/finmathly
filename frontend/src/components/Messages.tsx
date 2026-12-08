import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from 'react';

import { useLocation, useNavigationType } from 'react-router-dom';

import { usePreferences } from '../preferences/Preferences';
import { TEXT } from '../text/common';
import { LOADING, STILL_LOADING } from '../text/components';
import type { Language, Pair } from '../text/language';
import { DELAY_LOADING, DELAY_STILL_WORKING, DURATION_MESSAGE_MIN, DURATION_MESSAGE_NOTICE, DURATION_MESSAGE_WORD } from '../timing';
import { CloseIcon } from './icons';
import { useLeaving } from './useLeaving';

export type MessageLevel = 'info' | 'error';

export interface Message {
    level: MessageLevel;
    text(language: Language): string;
}

interface Shown extends Message {
    id: number;
}

const MessagesContext = createContext<{ show(message: Message): void; clear(): void; announce(text: Pair): void; silence(): void; wait(): () => void } | null>(null);

let nextId = 0;

export function MessagesProvider({ children }: { children: ReactNode }) {
    const [message, setMessage] = useState<Shown | null>(null);
    const show = useCallback((next: Message) => setMessage({ ...next, id: ++nextId }), []);
    const clear = useCallback(() => setMessage(null), []);
    const { t } = usePreferences();
    const [spoken, setSpoken] = useState<{ id: number; text: Pair } | null>(null);
    const announce = useCallback((text: Pair) => setSpoken({ id: ++nextId, text }), []);
    const silence = useCallback(() => setSpoken(null), []);
    const waits = useRef(0);
    const timers = useRef<number[]>([]);
    const wait = useCallback(() => {
        if (waits.current++ === 0) timers.current = [window.setTimeout(() => announce(LOADING), DELAY_LOADING), window.setTimeout(() => announce(STILL_LOADING), DELAY_STILL_WORKING)];
        return () => {
            if (--waits.current > 0) return;
            timers.current.forEach(clearTimeout);
            silence();
        };
    }, [announce, silence]);
    const value = useMemo(() => ({ show, clear, announce, silence, wait }), [show, clear, announce, silence, wait]);
    const { staying, leaving } = useLeaving(message);
    const { pathname } = useLocation();
    const redirected = useNavigationType() === 'REPLACE';
    const screen = useRef(pathname);

    useEffect(() => {
        if (screen.current === pathname) return;
        screen.current = pathname;
        if (!redirected) setMessage((now) => (now?.level === 'error' ? null : now));
    }, [pathname, redirected]);
    return (
        <MessagesContext.Provider value={value}>
            {children}
            <div className="msgs" role="status" aria-live="polite">
                {staying && <MessageBox key={staying.id} message={staying} leaving={leaving} onClose={clear} />}
            </div>
            <div className="sr" aria-live="polite">
                {spoken && <span key={spoken.id}>{t(spoken.text)}</span>}
            </div>
        </MessagesContext.Provider>
    );
}

export function Waiting() {
    const { wait } = useMessages();
    useEffect(() => wait(), [wait]);
    return null;
}

export function useMessages() {
    const messages = useContext(MessagesContext);
    if (!messages) throw new Error('useMessages needs a MessagesProvider');
    return messages;
}

const readingTime = (text: string) =>
    Math.max(DURATION_MESSAGE_MIN, DURATION_MESSAGE_NOTICE + DURATION_MESSAGE_WORD * text.split(/\s+/).filter(Boolean).length);

function MessageBox({ message, leaving, onClose }: { message: Shown; leaving: boolean; onClose(): void }) {
    const { language, t } = usePreferences();
    const ref = useRef<HTMLDivElement>(null);
    const [shown, setShown] = useState(false);
    const [held, setHeld] = useState(false);
    const text = message.text(language);
    const left = useRef(readingTime(text));

    useEffect(() => {
        const frame = requestAnimationFrame(() => setShown(true));
        return () => cancelAnimationFrame(frame);
    }, []);

    useEffect(() => {
        const height = ref.current?.offsetHeight ?? 0;
        document.documentElement.style.scrollPaddingBottom = `${height + 32}px`;
        return () => {
            document.documentElement.style.scrollPaddingBottom = '';
        };
    }, [text]);

    useEffect(() => {
        if (message.level !== 'info' || held || leaving) return;
        const started = performance.now();
        const timer = setTimeout(onClose, left.current);
        return () => {
            clearTimeout(timer);
            left.current -= performance.now() - started;
        };
    }, [message.level, held, leaving, onClose]);

    return (
        <div
            ref={ref}
            className={`msg ${message.level}${leaving ? ' out' : shown ? ' in' : ''}`}
            onMouseEnter={() => setHeld(true)}
            onMouseLeave={() => setHeld(false)}
            onFocus={() => setHeld(true)}
            onBlur={() => setHeld(false)}
        >
            <p>
                {message.level === 'error' && <span className="word">{t(TEXT.error)}</span>}
                {text}
            </p>
            <button type="button" className="btn icon" aria-label={t(TEXT.closeMessage)} onClick={onClose}>
                <CloseIcon />
            </button>
        </div>
    );
}
