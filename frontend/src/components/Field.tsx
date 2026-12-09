import { useEffect, useRef, useState, type ReactNode } from 'react';

import { usePreferences } from '../preferences/Preferences';
import { decimalText } from '../text/components';
import type { TipKey } from '../text/tips';
import { WithTip } from './ConceptTip';
import { useLocked } from './FormBody';
import { DELAY_TYPING } from '../timing';
import { CloseIcon } from './icons';
import { ReadOnlyValue } from './ReadOnly';

export function Field({ id, label, tip, text, onText, onLeave, onEnter, onFocus, error, check, reference, note, inputRef, kind = 'decimal', mono = false, full = false, clearLabel, onClear, readOnly = false, srLabel = false, children }: {
    id: string;
    label: string;
    tip?: TipKey;
    text: string;
    onText(text: string): void;
    onLeave?(): void;
    onEnter?(): void;
    onFocus?(): void;
    error?: string;
    check?(text: string): string | undefined;
    reference?: string;
    note?: ReactNode;
    inputRef?: React.Ref<HTMLInputElement>;
    kind?: 'text' | 'decimal';
    mono?: boolean;
    full?: boolean;
    clearLabel?: string;
    onClear?(): void;
    readOnly?: boolean;
    srLabel?: boolean;
    children?: ReactNode;
}) {
    const { t } = usePreferences();
    const locked = useLocked();
    const [revealed, setRevealed] = useState(false);
    const typed = useRef(false);
    const found = check?.(text);
    const shownError = error ?? (revealed ? found : undefined);

    useEffect(() => {
        if (!typed.current || !found || revealed) return;
        const wait = setTimeout(() => setRevealed(true), DELAY_TYPING);
        return () => clearTimeout(wait);
    }, [text, found, revealed]);

    const change = (next: string) => {
        typed.current = true;
        const invalid = check?.(next);
        if (!invalid) setRevealed(false);
        else if (error) setRevealed(true);
        onText(next);
    };
    const leave = () => {
        if (locked) return;
        if (typed.current && found) setRevealed(true);
        onLeave?.();
    };
    const described = [reference !== undefined && `${id}-ref`, shownError && `${id}-err`, note && `${id}-note`].filter(Boolean).join(' ');
    const input = (
        <input
            ref={inputRef}
            id={id}
            className={mono ? 'mono' : undefined}
            autoComplete="off"
            inputMode={kind === 'text' ? 'text' : 'decimal'}
            value={text}
            readOnly={locked || undefined}
            aria-disabled={locked || undefined}
            aria-invalid={shownError ? true : undefined}
            aria-describedby={described || undefined}
            onChange={(event) => change(event.target.value)}
            onBlur={leave}
            onKeyDown={(event) => {
                if (event.key !== 'Enter') return;
                if (typed.current && found) setRevealed(true);
                onEnter?.();
            }}
            onFocus={onFocus}
        />
    );
    return (
        <div className={`field${shownError ? ' invalid' : ''}${full ? ' full' : ''}${clearLabel ? ' clearable' : ''}${readOnly ? ' readonly' : ''}`}>
            {readOnly ? (
                <ReadOnlyValue label={label} tip={tip} value={text} mono={mono} srLabel={srLabel} />
            ) : (
                <div className={`lblrow${srLabel ? ' sr' : ''}`}>
                    <WithTip text={label} tip={tip} as="label" htmlFor={id} />
                </div>
            )}
            {readOnly ? null : clearLabel ? (
                <div className="box">
                    {input}
                    <button type="button" className="clr" aria-label={clearLabel} aria-disabled={locked || undefined} hidden={!text} onClick={locked ? undefined : onClear}>
                        <CloseIcon />
                    </button>
                </div>
            ) : (
                input
            )}
            {reference !== undefined && (
                <div className="ref" id={`${id}-ref`}>
                    {t(decimalText(reference))}
                </div>
            )}
            {shownError && !readOnly && (
                <div className="err" id={`${id}-err`}>
                    {shownError}
                </div>
            )}
            {note && (
                <div className="note" id={`${id}-note`}>
                    {note}
                </div>
            )}
            {children}
        </div>
    );
}
