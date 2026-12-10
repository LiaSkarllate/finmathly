import { createContext, useCallback, useContext, useEffect, useLayoutEffect, useMemo, useRef, useState, type ReactNode } from 'react';
import { createPortal } from 'react-dom';
import { useLocation } from 'react-router-dom';

import { usePreferences } from '../preferences/Preferences';
import { TEXT } from '../text/common';
import { TIPS, type TipKey } from '../text/tips';
import { InfoIcon } from './icons';
import { useLeaving } from './useLeaving';

interface OpenTip {
    id: string;
    tip: TipKey;
    button: HTMLButtonElement;
}

const TipsContext = createContext<{ open: OpenTip | null; toggle(next: OpenTip): void; close(): void } | null>(null);

export function TipsProvider({ children }: { children: ReactNode }) {
    const [open, setOpen] = useState<OpenTip | null>(null);
    const close = useCallback(() => setOpen(null), []);
    const toggle = useCallback((next: OpenTip) => setOpen((now) => (now?.id === next.id ? null : next)), []);
    const { key, pathname } = useLocation();

    useEffect(() => setOpen(null), [key, pathname]);

    useEffect(() => {
        if (!open) return;
        const onKey = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                setOpen(null);
                open.button.focus();
            }
        };
        const onClick = (event: MouseEvent) => {
            const target = event.target as Element;
            if (target.closest('.tipbtn') || document.getElementById(`tip-${open.id}`)?.contains(target)) return;
            setOpen(null);
        };
        document.addEventListener('keydown', onKey);
        document.addEventListener('click', onClick);
        return () => {
            document.removeEventListener('keydown', onKey);
            document.removeEventListener('click', onClick);
        };
    }, [open]);

    const value = useMemo(() => ({ open, toggle, close }), [open, toggle, close]);
    const { staying, leaving } = useLeaving(open);
    return (
        <TipsContext.Provider value={value}>
            {children}
            {staying && <TipText key={staying.id} {...staying} leaving={leaving} />}
        </TipsContext.Provider>
    );
}

function TipText({ id, tip, button, leaving }: OpenTip & { leaving: boolean }) {
    const { language } = usePreferences();
    const ref = useRef<HTMLDivElement>(null);
    const [shown, setShown] = useState(false);

    useLayoutEffect(() => {
        const element = ref.current;
        if (!element) return;
        const anchor = button.getBoundingClientRect();
        const width = document.documentElement.clientWidth;
        element.style.top = `calc(${anchor.bottom + window.scrollY}px + var(--space-8))`;
        element.style.left = `clamp(var(--space-16), ${anchor.left + window.scrollX}px - var(--space-8), ${width - element.offsetWidth}px - var(--space-16))`;
        const frame = requestAnimationFrame(() => setShown(true));
        return () => cancelAnimationFrame(frame);
    }, [button, language]);

    const blocks: ReactNode[] = [];
    let items: string[] = [];
    const flush = () => {
        if (items.length) blocks.push(<ul key={blocks.length}>{items.map((item) => <li key={item}>{item}</li>)}</ul>);
        items = [];
    };
    for (const line of TIPS[tip][language === 'pt-BR' ? 1 : 0].split('\n')) {
        if (line.startsWith('- ')) items.push(line.slice(2));
        else {
            flush();
            blocks.push(<p key={blocks.length}>{line}</p>);
        }
    }
    flush();

    return createPortal(
        <div ref={ref} id={`tip-${id}`} className={`tip${shown && !leaving ? ' in' : ''}`} role="note">
            {blocks}
        </div>,
        document.body,
    );
}

let nextId = 0;

export function WithTip({ text, tip, as: Text = 'span', htmlFor }: { text: string; tip?: TipKey; as?: 'span' | 'label'; htmlFor?: string }) {
    const space = text.lastIndexOf(' ');
    const className = Text === 'label' ? 'lbl' : undefined;
    if (!tip) return <Text className={className} htmlFor={htmlFor}>{text}</Text>;
    return (
        <>
            <Text className={className} htmlFor={htmlFor}>
                {text.slice(0, space + 1)}
                <span className="tipgap">{text.slice(space + 1)}</span>
            </Text>
            <TipButton tip={tip} name={text} glued />
        </>
    );
}

export function TipButton({ tip, name, glued = false }: { tip: TipKey; name: string; glued?: boolean }) {
    const { t } = usePreferences();
    const context = useContext(TipsContext);
    const [id] = useState(() => String(++nextId));
    if (!context) throw new Error('TipButton needs a TipsProvider');
    const expanded = context.open?.id === id;
    return (
        <button
            type="button"
            className={`tipbtn${glued ? ' glued' : ''}`}
            aria-label={t(TEXT.about) + name}
            aria-expanded={expanded}
            aria-describedby={expanded ? `tip-${id}` : undefined}
            onClick={(event) => context.toggle({ id, tip, button: event.currentTarget })}
        >
            <InfoIcon />
        </button>
    );
}
