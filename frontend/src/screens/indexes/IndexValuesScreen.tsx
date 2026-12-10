import { Fragment, useCallback, useEffect, useLayoutEffect, useRef, useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import { call } from '../../api/call';
import type { CallFailure, Index, IndexValue, IndexValueVersion, Page } from '../../api/types';
import { ActionButton } from '../../components/ActionButton';
import { Field } from '../../components/Field';
import { Layout } from '../../components/Layout';
import { useMessages } from '../../components/Messages';
import { Note } from '../../components/Note';
import { focusFirstInvalid } from '../../components/Record';
import { blockLabels, ListTable, SkeletonRows, useColumnWidths } from '../../components/RecordList';
import { Bar, Skeleton, SkeletonButton, SkeletonField } from '../../components/Skeleton';
import { formatDateTime, formatMonth, formatDate, formatMonthNumber, parseIsoDate, rewriteDate, rewriteNumber } from '../../format/format';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { TEXT } from '../../text/common';
import { LIST, requiredText } from '../../text/components';
import { HISTORY, INDEX, moreValuesLoaded, noValueFor, VALUE_LIST, VALUES, valueSaved, valuesFound, valueUnchanged } from '../../text/indexes';
import { checkInput } from '../../text/inputs';
import { pick, type Language, type Pair } from '../../text/language';
import { changeFailureText, readFailureText, RELOAD, SCROLL_AGAIN } from '../../text/registry';
import { isId } from '../ids';
import { NotFoundScreen } from '../NotFoundScreen';
import { mayHaveHappened, usePending, useRecord, type Pending } from '../registry';
import { ValueRow } from './ValueRow';
import { referenceShown, VALUE_COLUMNS, valueShown } from './values';
import { codeOf } from '../codes';
import { RANGE } from '../ranges';
import { DELAY_SEARCH } from '../../timing';

const PAGE = 50;

const monthName = (iso: string, monthly: boolean, language: Language) => (monthly ? formatMonth(iso, language) : formatDate(iso, language));

const searchTextOf = (iso: string, monthly: boolean, language: Language) => (!iso ? '' : monthly ? formatMonthNumber(iso) : formatDate(iso, language));

const keptDate = (params: URLSearchParams) => {
    const asked = parseIsoDate(params.get('referenceDate') ?? '');
    return 'value' in asked ? asked.value : '';
};

type FirstPage = { search: string; items: IndexValue[]; next: string | null };

export function IndexValuesScreen() {
    const { id } = useParams();
    return isId(id) ? <IndexValuesOf id={id} /> : <NotFoundScreen kind="index" />;
}

function IndexValuesOf({ id }: { id: string }) {
    const { t } = usePreferences();
    const [params] = useSearchParams();
    const asked = useRef('');
    asked.current = keptDate(params);
    const { loaded } = useRecord(id, (key) => registryServiceApi.getIndex(key), INDEX.notLoaded);
    const first = usePending<FirstPage>(id, async () => {
        const search = asked.current;
        const page = await registryServiceApi.listIndexValues(id, { referenceDate: search || undefined, limit: PAGE });
        return { search, items: page.items, next: page.next };
    }, VALUE_LIST.notLoaded);
    if (loaded.state === 'missing') return <NotFoundScreen kind="index" />;
    if (loaded.state !== 'ready' || first.state === 'loading') {
        return (
            <Layout
                title={VALUES}
                path={[VALUES, TEXT.indexes]}
                meta={
                    <>
                        {codeOf(id) ? <span className="mono">{codeOf(id)}</span> : loaded.state === 'failed' ? t(TEXT.index) : <Bar width="5ch" inline />} <Link to={`/indexes/${id}`}>{t(VALUE_LIST.backToIndex)}</Link>
                    </>
                }
            >
                {loaded.state === 'failed' ? <Note>{t(VALUE_LIST.didNotLoad)}</Note> : <ValuesSkeleton />}
            </Layout>
        );
    }
    return <Values key={loaded.record.id} index={loaded.record} first={first} />;
}

function ValuesSkeleton() {
    const { can } = useSession();
    const columns = VALUE_COLUMNS(true);
    const widths = useColumnWidths(columns);
    return (
        <Skeleton>
            {can('registry:write') && (
                <div className="calc-form">
                    <SkeletonField label={null} note={VALUE_LIST.correctDate} />
                    <SkeletonField label={null} reference />
                    <div className="go">
                        <SkeletonButton primary label={VALUE_LIST.save} waiting={TEXT.saving} stillWaiting={TEXT.stillSaving} />
                    </div>
                </div>
            )}
            <div className="filters values-search">
                <SkeletonField label={VALUE_LIST.searchByReferenceDate} />
            </div>
            <div className="lhost">
                <ListTable columns={columns} widths={widths} busy>
                    <SkeletonRows columns={columns} count={12} />
                </ListTable>
            </div>
        </Skeleton>
    );
}

function Values({ index: i, first }: { index: Index; first: Pending<FirstPage> }) {
    const { t, language } = usePreferences();
    const { can } = useSession();
    const messages = useMessages();
    const monthly = i.valueType === 'MONTHLY_INDEX_NUMBER';
    const columns = VALUE_COLUMNS(true);
    const widths = useColumnWidths(columns);
    const referenceLabel: Pair = monthly ? VALUE_LIST.referenceMonth : VALUE_LIST.referenceDate;
    const valueLabel: Pair = monthly ? VALUE_LIST.indexValue : VALUE_LIST.indexRate;
    const kind = monthly ? 'month' : 'date';
    const valueRange = monthly ? RANGE.monthlyIndexNumber : RANGE.dailyRate;

    const [referenceText, setReferenceText] = useState('');
    const [valueText, setValueText] = useState('');
    const [referenceError, setReferenceError] = useState<Pair | string>();
    const [valueError, setValueError] = useState<Pair | string>();
    const [saving, setSaving] = useState(false);
    const [recheck, setRecheck] = useState(false);
    const lastSaved = useRef<IndexValue | null>(null);
    const form = useRef<HTMLFormElement>(null);

    const [params, setParams] = useSearchParams();
    const kept = keptDate(params);
    const opening = useRef(first);
    const openedWith = first.state === 'ready' ? first.value.search : kept;
    const [searchText, setSearchText] = useState(() => searchTextOf(openedWith, monthly, language));
    const [search, setSearch] = useState(openedWith);
    const written = useRef(openedWith);
    const [rows, setRows] = useState<IndexValue[] | null>(first.state === 'ready' ? first.value.items : null);
    const [failed, setFailed] = useState(first.state === 'failed');
    const [next, setNext] = useState<string | null>(first.state === 'ready' ? first.value.next : null);
    const loadedFirst = useRef(`${openedWith}|0`);
    const [loadingMore, setLoadingMore] = useState(false);
    const [stalled, setStalled] = useState(false);
    const [round, setRound] = useState(0);
    const [open, setOpen] = useState<Record<string, IndexValueVersion[] | 'loading'>>({});
    const [announce, setAnnounce] = useState('');
    const host = useRef<HTMLDivElement>(null);
    const sentinel = useRef<HTMLDivElement>(null);
    const [fill, setFill] = useState(5);
    const keep = useRef(0);
    const generation = useRef(0);
    const latest = useRef({ t, messages });
    latest.current = { t, messages };

    const previousLanguage = useRef(language);
    useEffect(() => {
        const before = previousLanguage.current;
        previousLanguage.current = language;
        if (before === language) return;
        setValueText((text) => rewriteNumber(text, before, language));
        setRecheck(true);
        if (monthly) return;
        setReferenceText((text) => rewriteDate(text, before, language));
        setSearchText((text) => rewriteDate(text, before, language));
    }, [language, monthly]);

    // An error on the screen was written in the language of its check, so a change of language checks the form again.
    const check = () => ({
        reference: checkInput(kind, referenceText, language, requiredText(referenceLabel)),
        value: checkInput(monthly ? 'number' : 'rate', valueText, language, requiredText(valueLabel), null, valueRange),
    });
    const latestCheck = useRef(check);
    latestCheck.current = check;
    useEffect(() => {
        if (!recheck) return;
        setRecheck(false);
        const found = latestCheck.current();
        setReferenceError((shown) => (shown ? found.reference.error : shown));
        setValueError((shown) => (shown ? found.value.error : shown));
    }, [recheck]);

    useLayoutEffect(() => {
        if (host.current) setFill(Math.max(1, Math.ceil((innerHeight - host.current.getBoundingClientRect().top - 40) / 56)));
    }, []);

    const endPause = useCallback(() => {
        const checked = checkInput(kind, searchText, language, null);
        if (searchText.trim() && !checked.value) return;
        setSearch(checked.value ?? '');
    }, [searchText, kind, language]);
    useEffect(() => {
        const wait = setTimeout(endPause, DELAY_SEARCH);
        return () => clearTimeout(wait);
    }, [endPause]);

    useEffect(() => {
        if (kept === written.current) return;
        written.current = kept;
        setSearchText(searchTextOf(kept, monthly, language));
        setSearch(kept);
    }, [kept, monthly, language]);

    useEffect(() => {
        if (search === written.current) return;
        written.current = search;
        setParams(
            (before) => {
                const next = new URLSearchParams(before);
                if (search) next.set('referenceDate', search);
                else next.delete('referenceDate');
                return next;
            },
            { replace: true },
        );
    }, [search, setParams]);

    useEffect(() => {
        if (loadedFirst.current === `${search}|${round}`) {
            const page = opening.current;
            if (page.state === 'ready') setAnnounce(latest.current.t(valuesFound(page.value.items.length, !!page.value.next)));
            return;
        }
        loadedFirst.current = '';
        let current = true;
        setRows(null);
        setFailed(false);
        setOpen({});
        generation.current += 1;
        const wanted = Math.max(PAGE, keep.current);
        keep.current = 0;
        const read = async () => {
            const items: IndexValue[] = [];
            let before: string | null = null;
            do {
                const page: Page<IndexValue> = await call(() => registryServiceApi.listIndexValues(i.id, { referenceDate: search || undefined, before: before ?? undefined, limit: PAGE }));
                items.push(...page.items);
                before = page.next;
            } while (before && items.length < wanted);
            return { items, next: before };
        };
        read().then(
            (page) => {
                if (!current) return;
                setRows(page.items);
                setNext(page.next);
                setAnnounce(latest.current.t(valuesFound(page.items.length, !!page.next)));
            },
            (failure: CallFailure) => {
                if (!current) return;
                setFailed(true);
                latest.current.messages.show({ level: 'error', text: (lang) => readFailureText(VALUE_LIST.notLoaded, failure, RELOAD, lang) });
            },
        );
        return () => {
            current = false;
        };
    }, [i.id, search, round]);

    const loadMore = useCallback(async () => {
        if (loadingMore || !next || !rows) return;
        setLoadingMore(true);
        const asked = generation.current;
        try {
            const page = await call(() => registryServiceApi.listIndexValues(i.id, { referenceDate: search || undefined, before: next, limit: PAGE }));
            if (asked !== generation.current) return;
            setRows((before) => [...(before ?? []), ...page.items]);
            setNext(page.next);
            setAnnounce(t(moreValuesLoaded(page.items.length)));
        } catch (failure) {
            if (asked !== generation.current) return;
            setStalled(true);
            messages.show({ level: 'error', text: (lang) => readFailureText(VALUE_LIST.moreNotLoaded, failure as CallFailure, SCROLL_AGAIN, lang) });
            addEventListener('scroll', () => setStalled(false), { once: true });
        } finally {
            setLoadingMore(false);
        }
    }, [i.id, loadingMore, messages, next, rows, search, t]);

    useEffect(() => {
        if (!next || stalled || loadingMore || !sentinel.current) return;
        const watcher = new IntersectionObserver((entries) => entries.some((entry) => entry.isIntersecting) && loadMore(), { rootMargin: '0px 0px 400px 0px' });
        watcher.observe(sentinel.current);
        return () => watcher.disconnect();
    }, [next, stalled, loadingMore, loadMore, rows]);

    const toggle = async (referenceDate: string) => {
        if (open[referenceDate] === 'loading') return;
        if (open[referenceDate]) {
            setOpen(({ [referenceDate]: _closed, ...rest }) => rest);
            return;
        }
        setOpen((before) => ({ ...before, [referenceDate]: 'loading' }));
        try {
            const versions = await call(() => registryServiceApi.listIndexValueVersions(i.id, referenceDate));
            setOpen((before) => ({ ...before, [referenceDate]: versions }));
        } catch (failure) {
            setOpen(({ [referenceDate]: _closed, ...rest }) => rest);
            messages.show({ level: 'error', text: (lang) => readFailureText(VALUE_LIST.historyNotLoaded, failure as CallFailure, RELOAD, lang) });
        }
    };

    const save = async (event: React.FormEvent) => {
        event.preventDefault();
        if (saving) return;
        const { reference, value } = check();
        setReferenceError(reference.error);
        setValueError(value.error);
        if (reference.error || value.error) return focusFirstInvalid(form.current);
        messages.clear();
        setSaving(true);
        const referenceDate = reference.value!;
        try {
            // While the table loads again after a save, the value just saved tells its own version: without it, a second
            // save of the same date would ask to create a value that exists, and report a conflict with the first save.
            const justSaved = rows === null && lastSaved.current?.referenceDate === referenceDate ? lastSaved.current : null;
            const stored = rows?.find((row) => row.referenceDate === referenceDate) ?? justSaved;
            const answer = await call(() => registryServiceApi.putIndexValue(i.id, referenceDate, value.value!, stored ? stored.version : null));
            lastSaved.current = answer.value;
            const when = (lang: Language) => monthName(referenceDate, monthly, lang);
            if (stored && answer.value.version === stored.version) {
                messages.show({ level: 'info', text: (lang) => pick(lang, valueUnchanged(i.code, when(lang), stored.version)) });
                return;
            }
            messages.show({ level: 'info', text: (lang) => pick(lang, valueSaved(i.code, when(lang), answer.value.version)) });
            keep.current = rows?.length ?? 0;
            setRound((value) => value + 1);
        } catch (failure) {
            const why = failure as CallFailure;
            if (mayHaveHappened(why)) {
                keep.current = rows?.length ?? 0;
                setRound((value) => value + 1);
            } else if (why.kind === 'problem' && why.problem.type === '/problems/version-conflict') {
                if (why.problem.readVersion === null && search !== referenceDate) {
                    setSearchText(searchTextOf(referenceDate, monthly, language));
                    setSearch(referenceDate);
                } else {
                    keep.current = rows?.length ?? 0;
                    setRound((value) => value + 1);
                }
            }
            messages.show({ level: 'error', text: (lang) => changeFailureText('valueSaved', why, lang, { indexCode: i.code, referenceDate, indexMonthly: monthly }) });
        } finally {
            setSaving(false);
        }
    };

    const shown = (error: Pair | string | undefined) => (error === undefined ? undefined : typeof error === 'string' ? error : t(error));
    const when = (at: string) => {
        const moment = formatDateTime(at, language);
        return `${moment.date} ${moment.time}`;
    };

    return (
        <Layout
            title={VALUES}
            path={[VALUES, i.code, TEXT.indexes]}
            meta={
                <>
                    <span className="mono">{i.code}</span> <Link to={`/indexes/${i.id}`}>{t(VALUE_LIST.backToIndex)}</Link>
                </>
            }
        >
            {can('registry:write') && (
                <form ref={form} className="calc-form" noValidate onSubmit={save}>
                    <Field
                        id="v-ref"
                        kind="text"
                        tip="ref"
                        label={t(referenceLabel)}
                        text={referenceText}
                        onText={(text) => {
                            setReferenceText(text);
                            setReferenceError(undefined);
                        }}
                        error={shown(referenceError)}
                        check={(text) => checkInput(kind, text, language, requiredText(referenceLabel)).error}
                        note={t(monthly ? VALUE_LIST.correctMonth : VALUE_LIST.correctDate)}
                    />
                    <Field
                        id="v-val"
                        kind={monthly ? 'decimal' : 'text'}
                        tip="ivalue"
                        label={t(valueLabel)}
                        text={valueText}
                        onText={(text) => {
                            setValueText(text);
                            setValueError(undefined);
                        }}
                        error={shown(valueError)}
                        check={(text) => checkInput(monthly ? 'number' : 'rate', text, language, requiredText(valueLabel), null, valueRange).error}
                        reference={monthly ? undefined : (checkInput('rate', valueText, language, null).value ?? '')}
                    />
                    <div className="go">
                        <ActionButton type="submit" primary busy={saving} label={VALUE_LIST.save} waiting={TEXT.saving} stillWaiting={TEXT.stillSaving} />
                    </div>
                </form>
            )}
            <div className="filters values-search">
                <Field
                    id="v-search"
                    kind="text"
                    label={t(VALUE_LIST.searchByReferenceDate)}
                    text={searchText}
                    onText={setSearchText}
                    onLeave={endPause}
                    onEnter={endPause}
                    check={(text) => checkInput(kind, text, language, null).error}
                    clearLabel={t(LIST.clearSearch)}
                    onClear={() => {
                        setSearchText('');
                        setSearch('');
                        document.getElementById('v-search')?.focus();
                    }}
                />
            </div>
            <div className="lhost" ref={host} aria-busy={(rows === null && !failed) || loadingMore || undefined}>
                {failed ? (
                    <Note>{t(VALUE_LIST.didNotLoad)}</Note>
                ) : rows === null ? (
                    <ListTable columns={columns} widths={widths} busy>
                        <SkeletonRows columns={columns} count={fill} />
                    </ListTable>
                ) : !rows.length ? (
                    <Note>{search ? t(noValueFor(i.code, (language) => referenceShown(search, monthly, language))) : t(VALUE_LIST.noValues)}</Note>
                ) : (
                    <>
                        <ListTable columns={columns} widths={widths}>
                            {rows.map((value) => {
                                const history = open[value.referenceDate];
                                return (
                                    <Fragment key={value.referenceDate}>
                                        <ValueRow value={value} valueType={i.valueType}>
                                            <td role="cell" className="r">
                                                <ActionButton
                                                    quiet
                                                    fit
                                                    busy={history === 'loading'}
                                                    expanded={Array.isArray(history)}
                                                    label={Array.isArray(history) ? HISTORY.hide : HISTORY.show}
                                                    alternate={Array.isArray(history) ? HISTORY.show : HISTORY.hide}
                                                    waiting={HISTORY.loading}
                                                    stillWaiting={HISTORY.stillLoading}
                                                    onClick={() => toggle(value.referenceDate)}
                                                />
                                            </td>
                                        </ValueRow>
                                        {history && history !== 'loading' && (
                                            <tr role="row" className="hist">
                                                <td role="cell" colSpan={5} className="hist-cell">
                                                    <table role="table" className="blocks" style={blockLabels([t(TEXT.versionLabel), t(VALUE_LIST.indexValue), t(TEXT.createdBy), t(TEXT.createdAt), t(TEXT.sentToCalculation)])}>
                                                        <thead role="rowgroup">
                                                            <tr role="row">
                                                                <th role="columnheader">{t(TEXT.versionLabel)}</th>
                                                                <th role="columnheader" className="r">{t(VALUE_LIST.indexValue)}</th>
                                                                <th role="columnheader">{t(TEXT.createdBy)}</th>
                                                                <th role="columnheader">{t(TEXT.createdAt)}</th>
                                                                <th role="columnheader">{t(TEXT.sentToCalculation)}</th>
                                                            </tr>
                                                        </thead>
                                                        <tbody role="rowgroup">
                                                            {history.map((version) => (
                                                                <tr role="row" key={version.version}>
                                                                    <td role="cell" className="num">{version.version}</td>
                                                                    <td role="cell" className="r num">{valueShown(version.value, monthly, language)}</td>
                                                                    <td role="cell">{version.createdBy}</td>
                                                                    <td role="cell" className="when num">{when(version.createdAt)}</td>
                                                                    <td role="cell" className="when num">{version.publishedAt ? when(version.publishedAt) : t(TEXT.notYet)}</td>
                                                                </tr>
                                                            ))}
                                                        </tbody>
                                                    </table>
                                                </td>
                                            </tr>
                                        )}
                                    </Fragment>
                                );
                            })}
                            {loadingMore && <SkeletonRows columns={columns} count={5} extraClass="skrow" />}
                        </ListTable>
                        <div className="sentinel" ref={sentinel} aria-hidden="true" />
                    </>
                )}
            </div>
            <div className="sr" aria-live="polite">
                {announce}
            </div>
        </Layout>
    );
}
