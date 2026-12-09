import { useEffect, useRef, useState, type ReactNode } from 'react';

import { usePreferences } from '../preferences/Preferences';
import { TEXT } from '../text/common';
import type { TipKey } from '../text/tips';
import { WithTip } from './ConceptTip';
import { useLocked } from './FormBody';
import { CloseIcon, OpenIcon } from './icons';
import { ReadOnlyValue } from './ReadOnly';
import { useLeaving } from './useLeaving';

export interface ComboOption {
    value: string;
    label: string;
    detail?: string;
}

export function ComboBox({ id, label, tip, options, loading = false, value, onChange, emptyNote, error, clearLabel, full = false, readOnly = false, srLabel = false, children }: {
    id: string;
    label: string;
    tip?: TipKey;
    options: ComboOption[];
    loading?: boolean;
    value: string;
    onChange(value: string): void | boolean | Promise<boolean | void>;
    emptyNote: string;
    error?: string;
    clearLabel?: string;
    full?: boolean;
    readOnly?: boolean;
    srLabel?: boolean;
    children?: ReactNode;
}) {
    const { t } = usePreferences();
    const locked = useLocked();
    const labelOf = (v: string) => options.find((option) => option.value === v)?.label ?? '';
    const [text, setText] = useState(() => labelOf(value));
    const [open, setOpen] = useState(false);
    const [shown, setShown] = useState(false);
    const [pickedAtOnce, setPickedAtOnce] = useState(false);
    const { staying: listStays } = useLeaving(open ? true : null);
    const [active, setActive] = useState(-1);
    const list = useRef<HTMLUListElement>(null);
    const input = useRef<HTMLInputElement>(null);

    const selected = labelOf(value);
    const [shownLabel, setShownLabel] = useState(selected);
    if (shownLabel !== selected) {
        setShownLabel(selected);
        setText(selected);
    }

    useEffect(() => {
        if (!open) {
            setShown(false);
            return;
        }
        const frame = requestAnimationFrame(() => setShown(true));
        return () => cancelAnimationFrame(frame);
    }, [open]);

    useEffect(() => {
        list.current?.children[active]?.scrollIntoView({ block: 'nearest' });
    }, [active]);

    const query = text.trim().toLowerCase();
    const matching = options.filter(
        (option) =>
            !query ||
            labelOf(value).toLowerCase() === query ||
            option.label.toLowerCase().includes(query) ||
            (option.detail ?? '').toLowerCase().includes(query),
    );

    const openList = () => {
        if (locked) return;
        setPickedAtOnce(false);
        setOpen(true);
    };

    const asking = useRef(false);
    const choose = (option: ComboOption) => {
        setText(option.label);
        // The chosen value is content, so the list goes at once, without its fade-out.
        setPickedAtOnce(true);
        setOpen(false);
        setActive(-1);
        if (option.value === value || asking.current) return;
        asking.current = true;
        Promise.resolve(onChange(option.value))
            .then((kept) => {
                if (kept === false) setText(labelOf(value));
            })
            .finally(() => {
                asking.current = false;
            });
    };

    const leave = () => {
        if (asking.current || locked) return;
        const exact = options.find((option) => option.label.toLowerCase() === query);
        if (exact) choose(exact);
        else {
            setText(labelOf(value));
            setOpen(false);
            setActive(-1);
        }
    };

    const onKeyDown = (event: React.KeyboardEvent<HTMLInputElement>) => {
        if (locked) return;
        if (event.key === 'ArrowDown') {
            event.preventDefault();
            openList();
            setActive((k) => Math.min(k + 1, matching.length - 1));
        } else if (event.key === 'ArrowUp') {
            event.preventDefault();
            setActive((k) => Math.max(k - 1, 0));
        } else if (event.key === 'Enter' && open && matching[active]) {
            event.preventDefault();
            choose(matching[active]);
        } else if (event.key === 'Escape') {
            setText(labelOf(value));
            setOpen(false);
            setActive(-1);
        }
    };

    const empty = !loading && !options.length;
    const noted = empty && !!emptyNote;
    const described = [error && `${id}-err`, noted && `${id}-empty`, children && `${id}-more`].filter(Boolean).join(' ');

    if (readOnly) {
        return (
            <div className={`field readonly${full ? ' full' : ''}`}>
                <ReadOnlyValue label={label} tip={tip} value={selected} srLabel={srLabel} />
                {children}
            </div>
        );
    }

    return (
        <div className={`field combo${error ? ' invalid' : ''}${full ? ' full' : ''}${clearLabel ? ' clearable' : ''}`}>
            <div className={`lblrow${srLabel ? ' sr' : ''}`}>
                <WithTip text={label} tip={tip} as="label" htmlFor={id} />
            </div>
            <div className="box">
                <input
                    ref={input}
                    id={id}
                    role="combobox"
                    aria-expanded={open && !empty}
                    aria-controls={`${id}-list`}
                    aria-autocomplete="list"
                    aria-activedescendant={open && active >= 0 ? `${id}-o${active}` : undefined}
                    autoComplete="off"
                    aria-invalid={error ? true : undefined}
                    aria-describedby={described || undefined}
                    aria-busy={loading || undefined}
                    readOnly={locked || undefined}
                    aria-disabled={locked || undefined}
                    value={text}
                    onClick={openList}
                    onChange={(event) => {
                        setText(event.target.value);
                        openList();
                        setActive(0);
                    }}
                    onKeyDown={onKeyDown}
                    onBlur={leave}
                />
                {clearLabel && (
                    <button
                        type="button"
                        className="clr"
                        aria-label={clearLabel}
                        aria-disabled={locked || undefined}
                        hidden={!value}
                        onClick={() => {
                            if (locked) return;
                            setText('');
                            onChange('');
                            input.current?.focus();
                        }}
                    >
                        <CloseIcon />
                    </button>
                )}
                <span className="open">
                    <OpenIcon />
                </span>
            </div>
            <ul
                ref={list}
                id={`${id}-list`}
                role="listbox"
                aria-label={label}
                hidden={empty || !listStays || (!open && pickedAtOnce)}
                className={shown ? 'in' : undefined}
                onMouseDown={(event) => event.preventDefault()}
            >
                {loading ? (
                    [0, 1, 2].map((k) => (
                        <li key={k} className="note" aria-hidden="true">
                            <span className="skel" style={{ width: k === 2 ? '45%' : '70%' }} />
                        </li>
                    ))
                ) : matching.length ? (
                    matching.map((option, k) => (
                        <li
                            key={option.value}
                            id={`${id}-o${k}`}
                            role="option"
                            aria-selected={k === active}
                            onMouseMove={() => k !== active && setActive(k)}
                            onClick={() => choose(option)}
                        >
                            {option.label}
                            {option.detail && <small>{option.detail}</small>}
                        </li>
                    ))
                ) : (
                    <li className="note" role="option" aria-disabled="true" aria-selected={false}>
                        {t(TEXT.noOptionMatches)}
                    </li>
                )}
            </ul>
            {error && (
                <div className="err" id={`${id}-err`}>
                    {error}
                </div>
            )}
            {noted && (
                <div className="note" id={`${id}-empty`}>
                    {emptyNote}
                </div>
            )}
            {children && <div id={`${id}-more`}>{children}</div>}
        </div>
    );
}
