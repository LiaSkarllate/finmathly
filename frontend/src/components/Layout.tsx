import { useEffect, useRef, type ReactNode } from 'react';
import { useLocation } from 'react-router-dom';

import { usePreferences } from '../preferences/Preferences';
import { TEXT } from '../text/common';
import type { Pair } from '../text/language';

let arrived: string | undefined;

export const heightOfMain = () => document.getElementById('main')?.offsetHeight;

export function Layout({ title, heading, path, meta, actions, wide = true, minHeight, focus = 'title', children }: {
    title?: Pair;
    heading?: ReactNode;
    path: (Pair | string)[];
    meta?: ReactNode;
    actions?: ReactNode;
    wide?: boolean;
    minHeight?: number;
    focus?: 'title' | 'action' | 'none';
    children?: ReactNode;
}) {
    const { t } = usePreferences();
    const { key, pathname } = useLocation();
    const headingRef = useRef<HTMLHeadingElement>(null);
    const actionsRef = useRef<HTMLDivElement>(null);
    const mounted = useRef({ address: key + pathname, focus });
    const record = meta !== undefined || actions !== undefined;

    useEffect(() => {
        const { address, focus: target } = mounted.current;
        if (arrived !== address) {
            arrived = address;
            headingRef.current?.focus({ preventScroll: true });
            window.scrollTo(0, 0);
        } else if (target === 'action') {
            actionsRef.current?.querySelector<HTMLElement>('button')?.focus({ preventScroll: true });
        } else if (target === 'title' && document.activeElement === document.body) {
            headingRef.current?.focus({ preventScroll: true });
        }
    }, []);

    useEffect(() => {
        document.title = [...path.map((part) => (typeof part === 'string' ? part : t(part))), t(TEXT.product)].join(' – ');
    }, [path, t]);

    const h1 = (
        <h1 ref={headingRef} tabIndex={-1}>
            {heading ?? (title && t(title))}
        </h1>
    );

    return (
        <main id="main" className={wide ? undefined : 'narrow'} style={minHeight ? { minHeight } : undefined}>
            {heading === null ? null : record ? (
                <div className={`head rec${heading === undefined ? ' titled' : ''}`}>
                    <div>
                        {h1}
                        {meta && <div className="meta muted">{meta}</div>}
                    </div>
                    {actions && (
                        <div className="actions" ref={actionsRef}>
                            {actions}
                        </div>
                    )}
                </div>
            ) : (
                <div className="head">{h1}</div>
            )}
            {children}
        </main>
    );
}
