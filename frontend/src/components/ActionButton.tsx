import { useEffect, useLayoutEffect, useRef, useState } from 'react';

import { usePreferences } from '../preferences/Preferences';
import { useMessages } from './Messages';
import type { Pair } from '../text/language';
import { DELAY_LOADING, DELAY_STILL_WORKING } from '../timing';

export function ActionButton({ label, waiting, stillWaiting, busy, resumed = false, primary = false, quiet = false, fit = false, expanded, alternate, type = 'button', onClick }: {
    label: Pair;
    waiting: Pair;
    stillWaiting: Pair;
    busy: boolean;
    resumed?: boolean;
    primary?: boolean;
    quiet?: boolean;
    fit?: boolean;
    expanded?: boolean;
    alternate?: Pair;
    type?: 'button' | 'submit';
    onClick?(): void;
}) {
    const { language } = usePreferences();
    const [stage, setStage] = useState<0 | 1 | 2>(busy && resumed ? 1 : 0);
    const { announce, silence } = useMessages();
    const said = useRef({ waiting, stillWaiting });
    useLayoutEffect(() => {
        said.current = { waiting, stillWaiting };
    });

    useEffect(() => {
        if (!busy) {
            setStage(0);
            return;
        }
        const spoken = (text: Pair): Pair => [`${text[0]}…`, `${text[1]}…`];
        const loading = setTimeout(() => {
            setStage(1);
            announce(spoken(said.current.waiting));
        }, DELAY_LOADING);
        const still = setTimeout(() => {
            setStage(2);
            announce(spoken(said.current.stillWaiting));
        }, DELAY_STILL_WORKING);
        return () => {
            clearTimeout(loading);
            clearTimeout(still);
            silence();
        };
    }, [busy, announce, silence]);

    const texts = alternate ? [label, waiting, stillWaiting, alternate] : [label, waiting, stillWaiting];
    const current = language === 'pt-BR' ? 1 : 0;
    return (
        <button type={type} className={`btn${primary ? ' primary' : ''}${quiet ? ' quiet' : ''}`} aria-disabled={busy || undefined} aria-expanded={expanded} onClick={onClick}>
            <span className="btn-texts">
                {texts.flatMap((text, k) =>
                    [0, 1].map((v) => {
                        const shown = k === stage && v === current;
                        if (fit && !shown) return null;
                        return (
                            <span key={`${k}-${v}`} className="btn-text" aria-hidden={!shown || undefined} data-shown={shown || undefined}>
                                {text[v]}
                                {(k === 1 || k === 2) && (
                                    <span className="dots" aria-hidden="true">
                                        <i>.</i>
                                        <i>.</i>
                                        <i>.</i>
                                    </span>
                                )}
                            </span>
                        );
                    }),
                )}
            </span>
        </button>
    );
}
