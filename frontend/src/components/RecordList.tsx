import { useCallback, useEffect, useLayoutEffect, useRef, useState, type CSSProperties, type ReactNode } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';

import { call } from '../api/call';
import type { CallFailure, Page } from '../api/types';
import { formatDate, formatDateTime } from '../format/format';
import { usePreferences } from '../preferences/Preferences';
import { LIST, listNotLoaded, moreRecordsLoaded, moreRecordsNotLoaded, pluralEnding, recordsFound, recordsNotLoaded } from '../text/components';
import { CODE_LENGTH } from '../text/inputs';
import type { Language, Pair } from '../text/language';
import { readFailureText, RELOAD, SCROLL_AGAIN } from '../text/registry';
import type { TipKey } from '../text/tips';
import { TipButton } from './ConceptTip';
import { Waiting } from './Messages';
import { Field } from './Field';
import { useMessages } from './Messages';
import { Note } from './Note';
import { rememberCodes } from '../screens/codes';
import { DELAY_SEARCH } from '../timing';

export type ColumnKind = 'code' | 'text' | 'date' | 'when' | 'enum' | 'number' | 'button';

export interface Column {
    header: Pair;
    kind: ColumnKind;
    tip?: TipKey;
    right?: boolean;
    samples?: Pair[];
}

const PAGE = 50;

let ruler: HTMLDivElement | null = null;
function textWidth(text: string, cell: 'th' | 'td', className = ''): number {
    if (!ruler) {
        ruler = document.createElement('div');
        ruler.setAttribute('aria-hidden', 'true');
        ruler.style.cssText = 'position:absolute;left:-9999px;top:0;visibility:hidden';
        document.body.append(ruler);
    }
    ruler.innerHTML = `<table><tbody><tr><${cell}><span class="${className}" style="white-space:nowrap"></span></${cell}></tr></tbody></table>`;
    const span = ruler.querySelector('span')!;
    span.textContent = text;
    return span.getBoundingClientRect().width;
}

const both = (show: (language: Language) => string): string[] => [show('en-US'), show('pt-BR')];

export function useColumnWidths(columns: Column[]): number[] {
    const signature = JSON.stringify(columns);
    const measure = useCallback(
        () =>
            (JSON.parse(signature) as Column[]).map((column) => {
                if (column.kind === 'text') return 0;
                let width = Math.max(...column.header.map((text) => textWidth(text, 'th'))) + (column.tip ? 26 : 0);
                const samples: [string, string][] =
                    column.kind === 'code'
                        ? [['0'.repeat(12), 'mono']]
                        : column.kind === 'date'
                          ? both((language) => formatDate('2026-12-28', language)).map((text) => [text, 'num'])
                          : column.kind === 'when'
                            ? both((language) => formatDateTime(new Date(2026, 11, 28, 12, 0).toISOString(), language).date + ' ' + formatDateTime(new Date(2026, 11, 28, 12, 0).toISOString(), language).time).map((text) => [text, 'num'])
                            : (column.samples ?? []).flat().map((text) => [text, column.kind === 'number' ? 'num' : '']);
                for (const [text, className] of samples) width = Math.max(width, textWidth(text, 'td', className) + (column.kind === 'button' ? 16 : 0));
                return Math.ceil(width) + (column.kind === 'button' ? 0 : 12);
            }),
        [signature],
    );
    const [widths, setWidths] = useState<number[]>(() => columns.map(() => 0));
    useLayoutEffect(() => {
        setWidths(measure());
        let current = true;
        document.fonts?.ready.then(() => current && setWidths(measure()));
        return () => {
            current = false;
        };
    }, [measure]);
    return widths;
}

export const blockLabels = (labels: string[], least?: string): CSSProperties =>
    Object.fromEntries([...labels.map((label, k) => [`--l${k + 1}`, label ? JSON.stringify(label) : 'none']), ...(least ? [['--least', least]] : [])]) as CSSProperties;

const Bar = ({ width, right = false }: { width: string; right?: boolean }) => <span className="skel" style={{ width, marginLeft: right ? 'auto' : undefined }} />;

export function SkeletonRows({ columns, count, extraClass }: { columns: Column[]; count: number; extraClass?: string }) {
    return (
        <>
            <Waiting />
            {Array.from({ length: count }, (_, row) => (
                <tr role="row" key={`sk${row}`} className={extraClass} aria-hidden="true">
                    {columns.map((column, k) => (
                        <td role="cell" key={k} className={column.kind === 'button' ? 'r act' : column.right ? 'r' : column.kind === 'when' ? 'when' : undefined}>
                            {column.right ? (
                                <Bar width={column.kind === 'button' ? '80%' : '60%'} right />
                            ) : column.kind === 'when' ? (
                                <>
                                    <Bar width="100%" />
                                    <Bar width="45%" />
                                </>
                            ) : (
                                <Bar width={column.kind === 'text' ? '60%' : column.kind === 'date' ? '100%' : '70%'} />
                            )}
                        </td>
                    ))}
                </tr>
            ))}
        </>
    );
}

function useStacked(least: number) {
    const host = useRef<HTMLDivElement>(null);
    const [stacked, setStacked] = useState(false);
    useLayoutEffect(() => {
        const element = host.current;
        if (!element) return;
        const check = () => {
            const style = getComputedStyle(element);
            const room = element.clientWidth - parseFloat(style.paddingLeft) - parseFloat(style.paddingRight);
            setStacked(least > room + 1);
        };
        check();
        const observer = new ResizeObserver(check);
        observer.observe(element);
        return () => observer.disconnect();
    }, [least]);
    return { host, stacked };
}

export function ListTable({ columns, widths, busy = false, children }: { columns: Column[]; widths: number[]; busy?: boolean; children: ReactNode }) {
    const { t } = usePreferences();
    const least = widths.reduce((sum, width) => sum + width, 0) + (widths.some((width) => !width) ? 160 : 0);
    const { host, stacked } = useStacked(least);
    return (
        <div className="scroll" ref={host}>
            <table role="table" className={`blocks fixed${stacked ? ' stack' : ''}`} style={blockLabels(columns.map((column) => t(column.header)), `${least}px`)}>
                <colgroup>
                    {widths.map((width, k) => (
                        <col key={k} style={width ? { width: `${width}px` } : undefined} />
                    ))}
                </colgroup>
                <thead role="rowgroup">
                    <tr role="row">
                        {columns.map((column, k) => (
                            <th role="columnheader" key={k} className={column.right ? 'r' : undefined}>
                                {t(column.header)}
                                {column.tip && <TipButton tip={column.tip} name={t(column.header)} />}
                            </th>
                        ))}
                    </tr>
                </thead>
                <tbody role="rowgroup" aria-hidden={busy || undefined}>{children}</tbody>
            </table>
        </div>
    );
}

export const WhenCell = ({ at, by }: { at: string; by: string }) => {
    const { language } = usePreferences();
    const shown = formatDateTime(at, language);
    return (
        <td role="cell" className="when">
            <span className="num">{`${shown.date} ${shown.time}`}</span>
            <span>{by}</span>
        </td>
    );
};

export function RecordList<T extends { id: string; code: string }>({ title, feminine = false, columns, fetch, cells, rowPath, empty, filters, filterKey, hold = false }: {
    title: Pair;
    feminine?: boolean;
    columns: Column[];
    fetch(search: string, after: string | null, limit: number): Promise<Page<T>>;
    cells(item: T): ReactNode;
    rowPath(item: T): string;
    empty(search: string): Pair;
    filters?: ReactNode;
    filterKey?: string;
    hold?: boolean;
}) {
    const { t } = usePreferences();
    const messages = useMessages();
    const navigate = useNavigate();
    const widths = useColumnWidths(columns);
    const [params, setParams] = useSearchParams();
    const kept = (params.get('search') ?? '').slice(0, CODE_LENGTH);
    const [search, setSearch] = useState(kept);
    const [query, setQuery] = useState(kept.trim());
    const [rows, setRows] = useState<T[] | null>(null);
    const [failed, setFailed] = useState(false);
    const [next, setNext] = useState<string | null>(null);
    const [loadingMore, setLoadingMore] = useState(false);
    const [stalled, setStalled] = useState(false);
    const [announce, setAnnounce] = useState('');
    const host = useRef<HTMLDivElement>(null);
    const sentinel = useRef<HTMLDivElement>(null);
    const [fill, setFill] = useState(5);
    const plural = t(title).toLowerCase();
    const ending = pluralEnding(feminine);
    const generation = useRef(0);
    const latest = useRef({ t, messages, title, ending, empty });
    latest.current = { t, messages, title, ending, empty };

    const endPause = useCallback(() => setQuery(search.trim()), [search]);
    useEffect(() => {
        const wait = setTimeout(endPause, DELAY_SEARCH);
        return () => clearTimeout(wait);
    }, [endPause]);

    const written = useRef(kept);
    useEffect(() => {
        if (kept === written.current) return;
        written.current = kept;
        setSearch(kept);
        setQuery(kept);
    }, [kept]);

    useEffect(() => {
        if (query === written.current) return;
        written.current = query;
        setParams(
            (before) => {
                const next = new URLSearchParams(before);
                if (query) next.set('search', query);
                else next.delete('search');
                return next;
            },
            { replace: true },
        );
    }, [query, setParams]);

    useLayoutEffect(() => {
        if (!host.current) return;
        const rowHeight = host.current.querySelector('tbody tr')?.getBoundingClientRect().height || 56;
        setFill(Math.max(1, Math.ceil((innerHeight - host.current.getBoundingClientRect().top - 40) / rowHeight)));
    }, []);

    useEffect(() => {
        let current = true;
        setRows(null);
        setFailed(false);
        setNext(null);
        generation.current += 1;
        call(() => fetch(query, null, PAGE)).then(
            (page) => {
                if (!current) return;
                rememberCodes(page.items);
                setRows(page.items);
                setNext(page.next);
                setAnnounce(latest.current.t(page.items.length ? recordsFound(page.items.length, !!page.next, latest.current.ending) : latest.current.empty(query)));
            },
            (failure: CallFailure) => {
                if (!current) return;
                setFailed(true);
                const { title: name, ending: gender } = latest.current;
                latest.current.messages.show({ level: 'error', text: (language) => readFailureText(recordsNotLoaded(name, gender), failure, RELOAD, language) });
            },
        );
        return () => {
            current = false;
        };
    }, [query, fetch, filterKey]);

    const loadMore = useCallback(async () => {
        if (loadingMore || !next || !rows) return;
        setLoadingMore(true);
        const asked = generation.current;
        try {
            const page = await call(() => fetch(query, next, PAGE));
            if (asked !== generation.current) return;
            rememberCodes(page.items);
            setRows((before) => [...(before ?? []), ...page.items]);
            setNext(page.next);
            setAnnounce(t(moreRecordsLoaded(page.items.length, ending)));
        } catch (failure) {
            if (asked !== generation.current) return;
            setStalled(true);
            messages.show({ level: 'error', text: (language) => readFailureText(moreRecordsNotLoaded(title, ending), failure as CallFailure, SCROLL_AGAIN, language) });
            addEventListener('scroll', () => setStalled(false), { once: true });
        } finally {
            setLoadingMore(false);
        }
    }, [ending, fetch, loadingMore, messages, next, query, rows, t, title]);

    useEffect(() => {
        if (!next || stalled || loadingMore || !sentinel.current) return;
        const watcher = new IntersectionObserver((entries) => entries.some((entry) => entry.isIntersecting) && loadMore(), { rootMargin: '0px 0px 400px 0px' });
        watcher.observe(sentinel.current);
        return () => watcher.disconnect();
    }, [next, stalled, loadingMore, loadMore, rows]);

    return (
        <>
            <div className="filters">
                <Field
                    id="list-search"
                    kind="text"
                    label={t(LIST.searchByCode)}
                    text={search}
                    onText={(typed) => setSearch(typed.slice(0, CODE_LENGTH))}
                    onLeave={endPause}
                    onEnter={endPause}
                    clearLabel={t(LIST.clearSearch)}
                    onClear={() => {
                        setSearch('');
                        setQuery('');
                        document.getElementById('list-search')?.focus();
                    }}
                />
                {filters}
            </div>
            <div className="lhost" ref={host} aria-busy={(rows === null && !failed) || hold || loadingMore || undefined}>
                {(rows === null && !failed) || hold ? (
                    <ListTable columns={columns} widths={widths} busy>
                        <SkeletonRows columns={columns} count={fill} />
                    </ListTable>
                ) : failed ? (
                    <Note>{t(listNotLoaded(plural, feminine))}</Note>
                ) : rows && !rows.length ? (
                    <Note>{t(empty(query))}</Note>
                ) : (
                    rows && (
                        <>
                            <ListTable columns={columns} widths={widths}>
                                {rows.map((item) => (
                                    <tr
                                        role="row"
                                        key={item.id}
                                        className="link"
                                        onClick={(event) => {
                                            if ((event.target as HTMLElement).closest('a, button')) return;
                                            navigate(rowPath(item));
                                        }}
                                    >
                                        <td role="cell">
                                            <Link className="mono" to={rowPath(item)}>
                                                {item.code}
                                            </Link>
                                        </td>
                                        {cells(item)}
                                    </tr>
                                ))}
                                {loadingMore && <SkeletonRows columns={columns} count={5} extraClass="skrow" />}
                            </ListTable>
                            <div className="sentinel" ref={sentinel} aria-hidden="true" />
                        </>
                    )
                )}
            </div>
            <div className="sr" aria-live="polite">
                {announce}
            </div>
        </>
    );
}
