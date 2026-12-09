import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import { call } from '../../api/call';
import type { CallFailure, IndexSummary, Modality, ModalitySummary, Security, SecurityInput } from '../../api/types';
import { ActionButton } from '../../components/ActionButton';
import { ComboBox } from '../../components/ComboBox';
import { TipButton } from '../../components/ConceptTip';
import { useDialog } from '../../components/Dialog';
import { Field } from '../../components/Field';
import { FormBody } from '../../components/FormBody';
import { BothWidths } from '../../components/BothWidths';
import { Layout } from '../../components/Layout';
import { useMessages } from '../../components/Messages';
import { Note } from '../../components/Note';
import { Audit, focusFirstInvalid, Section } from '../../components/Record';
import { AUDIT_ITEMS, Bar, Skeleton, SkeletonButton, SkeletonField, SkeletonPairs } from '../../components/Skeleton';
import { useGuard, useUnsavedChanges } from '../../components/UnsavedChanges';
import { formatDate, formatDecimal, movePoint, parseDate, rewriteDate, rewriteNumber, untouchedRate } from '../../format/format';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { AMORTIZATION_BASE, EVENT_TYPE, TEXT } from '../../text/common';
import { AUDIT, chooseText, clearedText, DISCARD, requiredText, type Lost } from '../../text/components';
import { checkCode, checkInput, checkName, sentCode, sentName, type Range } from '../../text/inputs';
import { pick, type Language, type Pair } from '../../text/language';
import { changeFailureText, CHOOSE_AGAIN, NOT_LOADED, readFailureText, RELOAD } from '../../text/registry';
import { LABEL, LOST, SECTION, SECURITY, SECURITY_NOTES, securitySaved, securityUnchanged } from '../../text/securities';
import { isId } from '../ids';
import { NotFoundScreen } from '../NotFoundScreen';
import { isConflict, listed, mayHaveHappened, takenId, useIndexes, useModalities, useRecord, type Options } from '../registry';
import { ModalityRulesView } from './common';
import { codeOf } from '../codes';
import { RANGE } from '../ranges';

interface EventForm {
    key: number;
    date: string;
    type: string;
    fraction: string;
    original?: string;
}

interface Form {
    code: string;
    name: string;
    modalityId: string;
    issue: string;
    start: string;
    maturity: string;
    adjustment: string;
    faceValue: string;
    rate: string;
    indexId: string;
    percentage: string;
    base: string;
    events: EventForm[];
}

type Errors = Partial<Record<Exclude<keyof Form, 'events'>, string>> & { events?: Record<number, Partial<Record<'date' | 'type' | 'fraction', string>>> };

let nextKey = 0;
const SUGGESTED_PERCENTAGE = '100';
const percentText = (decimal: string | null, language: Language) => (decimal ? formatDecimal(movePoint(decimal, 2), language) : '');

const formOf = (s: Security | null, language: Language): Form =>
    s
        ? {
              code: s.code,
              name: s.name,
              modalityId: s.modalityId,
              issue: formatDate(s.issueDate, language),
              start: formatDate(s.compoundingStartDate, language),
              maturity: formatDate(s.maturityDate, language),
              adjustment: s.adjustmentStartDate ? formatDate(s.adjustmentStartDate, language) : '',
              faceValue: formatDecimal(s.faceValueAtIssue, language),
              rate: percentText(s.contractualRate, language),
              indexId: s.indexId ?? '',
              percentage: percentText(s.indexPercentage, language),
              base: s.amortizationBase ?? '',
              events: s.events.map((e) => ({ key: ++nextKey, date: formatDate(e.eventDate, language), type: e.eventType, fraction: percentText(e.amortizationFraction ?? null, language), original: e.amortizationFraction ?? undefined })),
          }
        : { code: '', name: '', modalityId: '', issue: '', start: '', maturity: '', adjustment: '', faceValue: '', rate: '', indexId: '', percentage: SUGGESTED_PERCENTAGE, base: '', events: [] };

const inOrder = (a: string, b: string) => (a < b ? -1 : a > b ? 1 : 0);

const comparable = (form: Form) => JSON.stringify({ ...form, events: form.events.map(({ key: _key, ...rest }) => rest) });

function rewrite(form: Form, from: Language, to: Language): Form {
    const date = (text: string) => rewriteDate(text, from, to);
    const number = (text: string) => rewriteNumber(text, from, to);
    return {
        ...form,
        issue: date(form.issue),
        start: date(form.start),
        maturity: date(form.maturity),
        adjustment: date(form.adjustment),
        faceValue: number(form.faceValue),
        rate: number(form.rate),
        percentage: number(form.percentage),
        events: form.events.map((e) => ({ ...e, date: date(e.date), fraction: number(e.fraction) })),
    };
}

const allowed = (m: Modality) =>
    [m.allowsInterestPayment && 'INTEREST_PAYMENT', m.allowsAmortization && 'AMORTIZATION', m.allowsInterestCapitalization && 'INTEREST_CAPITALIZATION'].filter(Boolean) as string[];

function fitTo(form: Form, m: Modality): Form {
    const next = { ...form };
    if (!m.hasContractualRate) next.rate = '';
    if (m.indexFactorApplication !== 'OUTSTANDING_FACE_VALUE') next.adjustment = '';
    else if (!next.adjustment && next.start) next.adjustment = next.start;
    if (m.category === 'FIXED_RATE') {
        next.indexId = '';
        next.percentage = '';
    } else if (!next.percentage) next.percentage = SUGGESTED_PERCENTAGE;
    const kinds = allowed(m);
    next.events = kinds.length ? next.events.map((e) => (kinds.includes(e.type) || !e.type ? e : { ...e, type: '' })) : [];
    if (!next.events.some((e) => e.type === 'AMORTIZATION')) next.base = '';
    return next;
}

function lostBy(before: Form, after: Form, suggested: Form | null): Lost[] {
    const gone = (key: 'rate' | 'adjustment' | 'indexId' | 'percentage' | 'base') => !!before[key] && !after[key] && before[key] !== suggested?.[key];
    const lost: Lost[] = [];
    if (gone('rate')) lost.push({ names: LOST.rate, feminine: true });
    if (gone('adjustment') && before.adjustment !== before.start) lost.push({ names: LOST.adjustment, feminine: true });
    if (gone('indexId')) lost.push({ names: LOST.index });
    if (gone('percentage')) lost.push({ names: LOST.percentage });
    if (before.events.length && !after.events.length) lost.push({ names: LOST.events, plural: true });
    else if (after.events.some((e, i) => before.events[i].type && !e.type)) lost.push({ names: LOST.eventType });
    if (gone('base')) lost.push({ names: LOST.base, feminine: true });
    return lost;
}

export function SecurityScreen() {
    const { id } = useParams();
    if (id !== undefined && !isId(id)) return <NotFoundScreen kind="security" />;
    return <SecurityRecord key={id ?? 'new'} id={id} />;
}

function SecurityRecord({ id }: { id?: string }) {
    const { t } = usePreferences();
    const { can } = useSession();
    const messages = useMessages();
    const { loaded, reload, saved, held } = useRecord(id, (key) => registryServiceApi.getSecurity(key), SECURITY.notLoaded);
    const modalities = useModalities();
    const indexes = useIndexes();
    const modalityId = loaded.state === 'ready' ? loaded.record.modalityId : '';
    const [rules, setRules] = useState<Record<string, Modality>>({});
    const [rulesFailed, setRulesFailed] = useState(false);

    useEffect(() => {
        if (!modalityId || rules[modalityId]) return;
        let current = true;
        call(() => registryServiceApi.getModality(modalityId)).then(
            (m) => current && setRules((before) => ({ ...before, [m.id]: m })),
            (failure: CallFailure) => {
                if (!current) return;
                setRulesFailed(true);
                messages.show({ level: 'error', text: (language) => readFailureText(SECURITY.notLoaded, failure, RELOAD, language) });
            },
        );
        return () => {
            current = false;
        };
    }, [modalityId, rules, messages]);

    const [round, setRound] = useState(0);

    if (!id) return <SecurityForm security={null} modalities={modalities} indexes={indexes} onSaved={saved} onReload={reload} />;
    if (loaded.state === 'missing') return <NotFoundScreen kind="security" />;
    const failed = loaded.state === 'failed' || modalities === 'failed' || indexes === 'failed' || rulesFailed;
    if (failed || loaded.state !== 'ready' || modalities === 'loading' || indexes === 'loading' || !rules[modalityId]) {
        return (
            <Layout
                heading={codeOf(id) ? <span className="mono">{codeOf(id)}</span> : failed ? t(TEXT.security) : <Bar width="10ch" inline />}
                path={[TEXT.security, TEXT.securities]}
                minHeight={held}
                focus={held === undefined ? 'title' : 'none'}
                meta={
                    failed ? (
                        <BackLink />
                    ) : (
                        <>
                            <span>
                                {t(TEXT.versionLabel)} <Bar width="2ch" inline />
                            </span>{' '}
                            <Link to={`/securities/${id}/versions`}>{t(SECURITY.versionHistory)}</Link>{' '}
                            {can('calculation:read') && <Link to={`/prices?security=${id}`}>{t(TEXT.priceCalculation)}</Link>} <BackLink />
                        </>
                    )
                }
                actions={!failed && can('registry:write') ? <SkeletonButton primary label={SECURITY.save} waiting={TEXT.saving} stillWaiting={TEXT.stillSaving} /> : undefined}
            >
                {!failed ? <SecuritySkeleton readOnly={!can('registry:write')} /> : <Note>{t(SECURITY.didNotLoad)}</Note>}
            </Layout>
        );
    }
    return (
        <SecurityForm
            key={`${loaded.record.version}-${round}`}
            security={loaded.record}
            modalities={modalities}
            indexes={indexes}
            rules={rules}
            afterSave={held !== undefined}
            onSaved={saved}
            onReload={() => {
                setRound((value) => value + 1);
                reload();
            }}
        />
    );
}

function SecuritySkeleton({ readOnly }: { readOnly: boolean }) {
    const { t } = usePreferences();
    return (
        <Skeleton>
            {readOnly && <Note>{t(SECURITY.noWrite)}</Note>}
            <Section title={SECTION.identification}>
                <div className="grid">
                    <SkeletonField label={LABEL.code} />
                    <SkeletonField label={LABEL.name} />
                    <SkeletonField label={LABEL.modality} tip="modality" />
                </div>
                <div className="rules">
                    <SkeletonPairs items={[[TEXT.category, 'category'], null, [TEXT.inputLimit, 'input'], [TEXT.intermediateCutRule, 'inter'], [TEXT.outputCutRule, 'output']]} />
                </div>
            </Section>
            <Section title={SECTION.dates}>
                <div className="grid">
                    <SkeletonField label={LABEL.issue} tip="issue" />
                    <SkeletonField label={LABEL.start} tip="compstart" />
                    <SkeletonField label={LABEL.maturity} tip="maturity" />
                    <SkeletonField label={null} />
                </div>
            </Section>
            <Section title={SECTION.remuneration}>
                <div className="grid refs">
                    <SkeletonField label={LABEL.faceValue} tip="vne" />
                    <SkeletonField label={null} reference />
                    <SkeletonField label={null} />
                    <SkeletonField label={null} reference />
                </div>
            </Section>
            <Section title={SECTION.events} tip="events">
                <div className="ev">
                    <div className="evtable">
                        <table role="table" className="blocks">
                            <colgroup>
                                <col className="q" />
                                <col className="q" />
                                <col />
                            </colgroup>
                            <thead role="rowgroup">
                                <tr role="row">
                                    <th role="columnheader">{t(LABEL.eventDate)}</th>
                                    <th role="columnheader">{t(LABEL.eventType)}</th>
                                    <th role="columnheader" />
                                </tr>
                            </thead>
                            <tbody role="rowgroup">
                                {[0, 1, 2].map((k) => (
                                    <tr role="row" key={k}>
                                        <td role="cell">
                                            <SkeletonField srLabel label={LABEL.eventDate} />
                                        </td>
                                        <td role="cell">
                                            <SkeletonField srLabel label={LABEL.eventType} />
                                        </td>
                                        <td role="cell" className="r">
                                            {!readOnly && <span className="btn quiet">{t(SECURITY.removeEvent)}</span>}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                    {!readOnly && (
                        <div className="event-actions">
                            <span className="btn"><BothWidths text={SECURITY.addEvent} /></span>
                        </div>
                    )}
                </div>
            </Section>
            <Section title={AUDIT.title}>
                <SkeletonPairs items={AUDIT_ITEMS} />
            </Section>
        </Skeleton>
    );
}

const BackLink = () => {
    const { t } = usePreferences();
    return <Link to="/securities">{t(SECURITY.backToList)}</Link>;
};

function SecurityForm({ security: s, modalities, indexes, rules: known = {}, afterSave = false, onSaved, onReload }: { security: Security | null; modalities: Options<ModalitySummary>; indexes: Options<IndexSummary>; rules?: Record<string, Modality>; afterSave?: boolean; onSaved(): void; onReload(): void }) {
    const { t, language } = usePreferences();
    const { can } = useSession();
    const messages = useMessages();
    const ask = useDialog();
    const navigate = useNavigate();
    const { setDirty } = useGuard();
    const readOnly = !can('registry:write');
    const [saved, setSaved] = useState(() => formOf(s, language));
    const [form, setForm] = useState(saved);
    const [errors, setErrors] = useState<Errors>({});
    const [recheck, setRecheck] = useState(false);
    const [busy, setBusy] = useState(false);
    const [reloadable, setReloadable] = useState(false);
    const [taken, setTaken] = useState<string | null>(null);
    const [rules, setRules] = useState<Record<string, Modality>>(known);
    const body = useRef<HTMLDivElement>(null);
    const dirty = !readOnly && comparable(form) !== comparable(saved);
    useUnsavedChanges(dirty);

    const previousLanguage = useRef(language);
    useEffect(() => {
        const before = previousLanguage.current;
        previousLanguage.current = language;
        if (before === language) return;
        setForm((current) => rewrite(current, before, language));
        setSaved((current) => rewrite(current, before, language));
        setRecheck(true);
    }, [language]);

    const modality = form.modalityId ? rules[form.modalityId] : undefined;
    useEffect(() => {
        if (!form.modalityId || rules[form.modalityId]) return;
        let current = true;
        call(() => registryServiceApi.getModality(form.modalityId)).then(
            (m) => current && setRules((before) => ({ ...before, [m.id]: m })),
            () => undefined,
        );
        return () => {
            current = false;
        };
    }, [form.modalityId, rules]);

    const adjusted = modality?.indexFactorApplication === 'OUTSTANDING_FACE_VALUE';
    const types = modality ? allowed(modality) : [];
    const amortizes = types.includes('AMORTIZATION');
    const hasAmortization = form.events.some((e) => e.type === 'AMORTIZATION');
    const limit = modality?.inputDecimalPlaces ?? null;

    useEffect(() => {
        if (!modality) return;
        setForm((current) => {
            const next = fitTo(current, modality);
            return comparable(next) === comparable(current) ? current : next;
        });
    }, [modality]);

    const set = <K extends keyof Form>(key: K, value: Form[K]) => {
        setForm((before) => ({ ...before, [key]: value }));
        if (errors[key as keyof Errors]) setErrors((before) => ({ ...before, [key]: undefined }));
    };
    const setEvent = (key: number, change: Partial<EventForm>) => {
        setForm((before) => ({ ...before, events: before.events.map((e) => (e.key === key ? { ...e, ...change } : e)) }));
        if (errors.events?.[key]) setErrors((before) => ({ ...before, events: { ...before.events, [key]: {} } }));
    };

    const chooseModality = async (next: string) => {
        const previous = form.modalityId;
        let target = rules[next];
        if (!target) {
            try {
                target = await call(() => registryServiceApi.getModality(next));
                setRules((before) => ({ ...before, [target.id]: target }));
            } catch (failure) {
                messages.show({ level: 'error', text: (lang) => readFailureText(TEXT.modalityNotLoaded, failure as CallFailure, CHOOSE_AGAIN, lang) });
                return false;
            }
        }
        // The rules may have taken a moment to load, so the question is about the form as it is now, with anything typed meanwhile.
        const now = latestForm.current;
        const lost = previous ? lostBy(now, fitTo(now, target), s ? null : formOf(null, language)) : [];
        if (lost.length) {
            const answer = await ask({
                title: SECURITY.changeModalityTitle,
                body: clearedText(lost),
                confirm: SECURITY.changeModality,
                cancel: TEXT.keepModality,
            });
            if (!answer.confirmed) return false;
        }
        set('modalityId', next);
        return true;
    };

    const fillStarts = (from: 'issue' | 'start') => {
        setForm((before) => {
            const next = { ...before };
            if (from === 'issue' && !next.start.trim() && 'value' in parseDate(next.issue, language)) next.start = next.issue;
            if (adjusted && !next.adjustment.trim() && 'value' in parseDate(next.start, language)) next.adjustment = next.start;
            return next;
        });
    };

    const addEvent = () => {
        if (busy) return;
        const key = ++nextKey;
        setForm((before) => ({ ...before, events: [...before.events, { key, date: '', type: '', fraction: '' }] }));
        requestAnimationFrame(() => document.getElementById(`ev-d-${key}`)?.focus());
    };
    const removeEvent = (key: number) => {
        if (busy) return;
        const at = form.events.findIndex((e) => e.key === key);
        const neighbour = form.events[at + 1] ?? form.events[at - 1];
        setForm((before) => ({ ...before, events: before.events.filter((e) => e.key !== key) }));
        requestAnimationFrame(() => document.getElementById(neighbour ? `ev-x-${neighbour.key}` : 'ev-add')?.focus());
    };

    const validate = () => {
        const found: Errors = {};
        const L = (pair: Pair) => t(pair);
        const date = (key: 'issue' | 'start' | 'maturity' | 'adjustment', label: Pair) => {
            const checked = checkInput('date', form[key], language, requiredText(label));
            if (checked.error) found[key] = checked.error;
            return checked.value ?? '';
        };
        const wrongCode = checkCode(form.code, requiredText(LABEL.code));
        if (wrongCode) found.code = L(wrongCode);
        const wrongName = checkName(form.name, requiredText(LABEL.name));
        if (wrongName) found.name = L(wrongName);
        if (!form.modalityId) found.modalityId = L(chooseText(LABEL.modality));
        const issue = date('issue', LABEL.issue);
        const start = date('start', LABEL.start);
        const maturity = date('maturity', LABEL.maturity);
        const adjustment = adjusted ? date('adjustment', LABEL.adjustment) : '';
        const face = checkInput('number', form.faceValue, language, requiredText(LABEL.faceValue), limit, RANGE.faceValue);
        if (face.error) found.faceValue = face.error;
        const indexed = !!modality && modality.category !== 'FIXED_RATE';
        const rate = checkInput('rate', form.rate, language, modality?.hasContractualRate ? requiredText(LABEL.rate) : null, limit, RANGE.contractualRate);
        if (rate.error) found.rate = rate.error;
        if (indexed && !form.indexId) found.indexId = L(chooseText(LABEL.index));
        const percentage = checkInput('rate', form.percentage, language, indexed ? requiredText(LABEL.percentage) : null, limit, RANGE.indexPercentage);
        if (percentage.error) found.percentage = percentage.error;
        const events: SecurityInput['events'] = [];
        const eventErrors: NonNullable<Errors['events']> = {};
        for (const e of form.events) {
            const own: Partial<Record<'date' | 'type' | 'fraction', string>> = {};
            const day = checkInput('date', e.date, language, requiredText(LABEL.eventDate));
            if (day.error) own.date = day.error;
            if (!e.type) own.type = L(chooseText(LABEL.eventType));
            const fraction = e.type === 'AMORTIZATION' ? checkInput('rate', e.fraction, language, requiredText(LABEL.fraction), limit, RANGE.amortizationFraction) : { value: '' };
            if (fraction.error) own.fraction = fraction.error;
            if (Object.keys(own).length) eventErrors[e.key] = own;
            else events.push({ eventDate: day.value!, eventType: e.type as SecurityInput['events'][number]['eventType'], amortizationFraction: (e.type === 'AMORTIZATION' && untouchedRate(e.fraction, e.original, language)) || fraction.value || null });
        }
        if (Object.keys(eventErrors).length) found.events = eventErrors;
        if (hasAmortization && !form.base) found.base = L(chooseText(LABEL.base));
        return { found, issue, start, maturity, adjustment, face, rate, percentage, events };
    };

    const latestValidate = useRef(validate);
    latestValidate.current = validate;
    const latestForm = useRef(form);
    latestForm.current = form;
    useEffect(() => {
        if (!recheck) return;
        setRecheck(false);
        setErrors((shown) => (Object.values(shown).some(Boolean) ? latestValidate.current().found : shown));
    }, [recheck]);

    const save = async () => {
        if (busy) return;
        const { found, issue, start, maturity, adjustment, face, rate, percentage, events } = validate();
        setErrors(found);
        if (Object.values(found).some(Boolean)) return focusFirstInvalid(body.current);
        messages.clear();
        const input: SecurityInput = {
            code: sentCode(form.code),
            name: sentName(form.name),
            modalityId: form.modalityId,
            faceValueAtIssue: face.value!,
            issueDate: issue,
            compoundingStartDate: start,
            adjustmentStartDate: adjustment || null,
            maturityDate: maturity,
            contractualRate: untouchedRate(form.rate, s?.contractualRate, language) ?? (rate.value || null),
            indexId: form.indexId || null,
            indexPercentage: untouchedRate(form.percentage, s?.indexPercentage, language) ?? (percentage.value || null),
            amortizationBase: (hasAmortization ? form.base : null) as SecurityInput['amortizationBase'],
            events: [...events].sort((a, b) => inOrder(a.eventDate, b.eventDate)),
        };
        setBusy(true);
        try {
            const answer = await call(() => (s ? registryServiceApi.replaceSecurity(s.id, input, s.version) : registryServiceApi.createSecurity(input)));
            if (s && answer.version === s.version) {
                // The screen is not loaded again after a save that changes nothing, so it sorts its own rows.
                // A form that the user changed during the call keeps its rows where they are.
                const dateOf = new Map(form.events.map((e, k) => [e.key, events[k].eventDate]));
                const sorted = { ...form, events: [...form.events].sort((a, b) => inOrder(dateOf.get(a.key)!, dateOf.get(b.key)!)) };
                const untouched = latestForm.current === form;
                if (untouched) setForm(sorted);
                setSaved(untouched ? sorted : form);
                messages.show({ level: 'info', text: (lang) => pick(lang, securityUnchanged(s.version)) });
                return;
            }
            setDirty(false);
            messages.show({ level: 'info', text: (lang) => pick(lang, securitySaved(answer.version)) });
            if (s) onSaved();
            else navigate(`/securities/${answer.id}`, { replace: true });
        } catch (failure) {
            const why = failure as CallFailure;
            if (isConflict(why) || (s && mayHaveHappened(why))) setReloadable(true);
            setTaken(takenId(why, 'securityId'));
            messages.show({ level: 'error', text: (lang) => changeFailureText('securitySaved', why, lang, { readVersion: s?.version, isNew: !s }) });
        } finally {
            setBusy(false);
        }
    };

    const reload = async () => {
        if (busy) return;
        if (dirty) {
            const answer = await ask({
                title: DISCARD.title,
                body: SECURITY.reloadReplaces,
                confirm: DISCARD.confirm,
                cancel: DISCARD.cancel,
            });
            if (!answer.confirmed) return;
        }
        setDirty(false);
        messages.clear();
        onReload();
    };

    const err = (key: Exclude<keyof Form, 'events'>) => errors[key];
    const codeError = (text: string) => {
        const wrong = checkCode(text, requiredText(LABEL.code));
        return wrong && t(wrong);
    };
    const nameError = (text: string) => {
        const wrong = checkName(text, requiredText(LABEL.name));
        return wrong && t(wrong);
    };
    const showSentCode = () => setForm((before) => (sentCode(before.code) === before.code ? before : { ...before, code: sentCode(before.code) }));
    const typed = (kind: 'date' | 'number' | 'rate', label: Pair | null, places?: number | null, range?: Range) => (text: string) => checkInput(kind, text, language, label && requiredText(label), places, range).error;
    const chooseFirst = (what: Pair) => <Note>{t(what)}</Note>;

    return (
        <Layout
            heading={s ? <span className="mono">{s.code}</span> : t(SECURITY.new)}
            path={s ? [s.code, TEXT.securities] : [SECURITY.new, TEXT.securities]}
            focus={afterSave ? 'action' : 'title'}
            meta={
                s ? (
                    <>
                        <span>
                            {t(TEXT.versionLabel)} {s.version}
                        </span>{' '}
                        <Link to={`/securities/${s.id}/versions`}>{t(SECURITY.versionHistory)}</Link>{' '}
                        {can('calculation:read') && <Link to={`/prices?security=${s.id}`}>{t(TEXT.priceCalculation)}</Link>} <BackLink />
                    </>
                ) : (
                    <BackLink />
                )
            }
            actions={
                readOnly ? undefined : (
                    <>
                        {taken ? (
                            <button type="button" className="btn" onClick={() => navigate(`/securities/${taken}`)}>
                                <BothWidths text={SECURITY.openTaken} />
                            </button>
                        ) : (
                            reloadable && (
                                <button type="button" className="btn" aria-disabled={busy || undefined} onClick={reload}>
                                    <BothWidths text={SECURITY.reload} />
                                </button>
                            )
                        )}
                        <ActionButton primary busy={busy} label={SECURITY.save} waiting={TEXT.saving} stillWaiting={TEXT.stillSaving} onClick={save} />
                    </>
                )
            }
        >
            <FormBody ref={body} saving={busy}>
                {readOnly && <Note>{t(SECURITY.noWrite)}</Note>}
                <Section title={SECTION.identification}>
                    <div className="grid">
                        <Field id="s-code" kind="text" mono readOnly={readOnly} label={t(LABEL.code)} text={form.code} onText={(value) => set('code', value)} onLeave={showSentCode} error={err('code')} check={codeError} />
                        <Field id="s-name" kind="text" readOnly={readOnly} label={t(LABEL.name)} text={form.name} onText={(value) => set('name', value)} error={err('name')} check={nameError} />
                        <ComboBox
                            id="s-mod"
                            tip="modality"
                            readOnly={readOnly}
                            label={t(LABEL.modality)}
                            options={listed(modalities).map((m) => ({ value: m.id, label: m.code, detail: m.name }))}
                            value={form.modalityId}
                            onChange={chooseModality}
                            error={err('modalityId')}
                            loading={modalities === 'loading'}
                            emptyNote={t(modalities === 'failed' ? NOT_LOADED.modalities : SECURITY.noModalityYet)}
                        />
                    </div>
                    {modality && <ModalityRulesView rules={modality} />}
                </Section>
                <Section title={SECTION.dates}>
                    <div className="grid">
                        <Field id="s-issue" kind="text" tip="issue" readOnly={readOnly} label={t(LABEL.issue)} text={form.issue} onText={(value) => set('issue', value)} onLeave={() => fillStarts('issue')} error={err('issue')} check={typed('date', LABEL.issue)} />
                        <Field id="s-start" kind="text" tip="compstart" readOnly={readOnly} label={t(LABEL.start)} text={form.start} onText={(value) => set('start', value)} onLeave={() => fillStarts('start')} error={err('start')} check={typed('date', LABEL.start)} />
                        <Field id="s-mat" kind="text" tip="maturity" readOnly={readOnly} label={t(LABEL.maturity)} text={form.maturity} onText={(value) => set('maturity', value)} error={err('maturity')} check={typed('date', LABEL.maturity)} />
                        <div>
                            {modality &&
                                (adjusted ? (
                                    <Field id="s-adj" kind="text" tip="adjstart" readOnly={readOnly} label={t(LABEL.adjustment)} text={form.adjustment} onText={(value) => set('adjustment', value)} error={err('adjustment')} check={typed('date', LABEL.adjustment)} />
                                ) : (
                                    <Note>{t(SECURITY_NOTES.adjustment(modality.code))}</Note>
                                ))}
                        </div>
                    </div>
                </Section>
                <Section title={SECTION.remuneration}>
                    <div className="grid refs">
                        <Field id="s-vne" tip="vne" readOnly={readOnly} label={t(LABEL.faceValue)} text={form.faceValue} onText={(value) => set('faceValue', value)} error={err('faceValue')} check={typed('number', LABEL.faceValue, limit, RANGE.faceValue)} />
                        {!modality ? (
                            chooseFirst(SECURITY.modalityFirstForFields)
                        ) : (
                            <>
                                {modality.hasContractualRate ? (
                                    <Field
                                        id="s-rate"
                                        kind="text"
                                        tip="contract"
                                        readOnly={readOnly}
                                        label={t(LABEL.rate)}
                                        text={form.rate}
                                        onText={(value) => set('rate', value)}
                                        error={err('rate')}
                                        check={typed('rate', LABEL.rate, limit, RANGE.contractualRate)}
                                        reference={checkInput('rate', form.rate, language, null).value ?? ''}
                                    />
                                ) : (
                                    <Note>{t(SECURITY_NOTES.rate(modality.code))}</Note>
                                )}
                                {modality.category !== 'FIXED_RATE' ? (
                                    <>
                                        <ComboBox
                                            id="s-idx"
                                            tip="index"
                                            readOnly={readOnly}
                                            label={t(LABEL.index)}
                                            options={listed(indexes).map((i) => ({ value: i.id, label: i.code, detail: i.name }))}
                                            loading={indexes === 'loading'}
                                            value={form.indexId}
                                            onChange={(value) => set('indexId', value)}
                                            error={err('indexId')}
                                            emptyNote={t(indexes === 'failed' ? NOT_LOADED.indexes : SECURITY.noIndexYet)}
                                        />
                                        <Field
                                            id="s-pct"
                                            tip="idxpct"
                                            readOnly={readOnly}
                                            label={t(LABEL.percentage)}
                                            text={form.percentage}
                                            onText={(value) => set('percentage', value)}
                                            error={err('percentage')}
                                            check={typed('rate', LABEL.percentage, limit, RANGE.indexPercentage)}
                                            reference={checkInput('rate', form.percentage, language, null).value ?? ''}
                                        />
                                    </>
                                ) : (
                                    <Note>{t(SECURITY_NOTES.index(modality.code))}</Note>
                                )}
                            </>
                        )}
                    </div>
                </Section>
                <section className="sec">
                    <h2>
                        {t(SECTION.events)}
                        <TipButton tip="events" name={t(SECTION.events)} />
                    </h2>
                    <div className="ev">
                        {!modality ? (
                            chooseFirst(SECURITY.modalityFirstForEvents)
                        ) : !types.length ? (
                            <Note>{t(SECURITY_NOTES.noEvents(modality.code))}</Note>
                        ) : (
                            <>
                                {!form.events.length ? (
                                    <Note>{t(SECURITY_NOTES.empty)}</Note>
                                ) : (
                                    <>
                                        <div className="evtable">
                                            <table role="table" className="blocks">
                                                <colgroup>
                                                    <col className="q" />
                                                    <col className="q" />
                                                    {amortizes && <col className="q" />}
                                                    <col />
                                                </colgroup>
                                                <thead role="rowgroup">
                                                    <tr role="row">
                                                        <th role="columnheader">
                                                            {t(LABEL.eventDate)}
                                                            <TipButton tip="eventdate" name={t(LABEL.eventDate)} />
                                                        </th>
                                                        <th role="columnheader">
                                                            {t(LABEL.eventType)}
                                                            <TipButton tip="eventtype" name={t(LABEL.eventType)} />
                                                        </th>
                                                        {amortizes && (
                                                            <th role="columnheader">
                                                                {t(LABEL.fraction)}
                                                                <TipButton tip="amortfrac" name={t(SECURITY.amortizationFraction)} />
                                                            </th>
                                                        )}
                                                        <th role="columnheader" />
                                                    </tr>
                                                </thead>
                                                <tbody role="rowgroup">
                                                    {form.events.map((e) => (
                                                        <tr role="row" key={e.key}>
                                                            <td role="cell">
                                                                <Field
                                                                    id={`ev-d-${e.key}`}
                                                                    kind="text"
                                                                    srLabel
                                                                    readOnly={readOnly}
                                                                    label={t(LABEL.eventDate)}
                                                                    text={e.date}
                                                                    onText={(value) => setEvent(e.key, { date: value })}
                                                                    error={errors.events?.[e.key]?.date}
                                                                    check={typed('date', LABEL.eventDate)}
                                                                />
                                                            </td>
                                                            <td role="cell">
                                                                <ComboBox
                                                                    id={`ev-t-${e.key}`}
                                                                    srLabel
                                                                    readOnly={readOnly}
                                                                    label={t(LABEL.eventType)}
                                                                    options={types.map((type) => ({ value: type, label: t(EVENT_TYPE[type]) }))}
                                                                    value={e.type}
                                                                    onChange={(value) => setEvent(e.key, { type: value, fraction: value === 'AMORTIZATION' ? e.fraction : '' })}
                                                                    error={errors.events?.[e.key]?.type}
                                                                    emptyNote=""
                                                                />
                                                            </td>
                                                            {amortizes && (
                                                                <td role="cell">
                                                                    {e.type === 'AMORTIZATION' && (
                                                                        <Field
                                                                            id={`ev-f-${e.key}`}
                                                                            srLabel
                                                                            readOnly={readOnly}
                                                                            label={t(LABEL.fraction)}
                                                                            text={e.fraction}
                                                                            onText={(value) => setEvent(e.key, { fraction: value })}
                                                                            error={errors.events?.[e.key]?.fraction}
                                                                            check={typed('rate', LABEL.fraction, limit, RANGE.amortizationFraction)}
                                                                            reference={checkInput('rate', e.fraction, language, null).value ?? ''}
                                                                        />
                                                                    )}
                                                                </td>
                                                            )}
                                                            <td role="cell" className="r">
                                                                {!readOnly && (
                                                                    <button type="button" id={`ev-x-${e.key}`} className="btn quiet" aria-disabled={busy || undefined} onClick={() => removeEvent(e.key)}>
                                                                        {t(SECURITY.removeEvent)}
                                                                    </button>
                                                                )}
                                                            </td>
                                                        </tr>
                                                    ))}
                                                </tbody>
                                            </table>
                                        </div>
                                        {amortizes && <p className="note event-note">{t(SECURITY.onlyAmortization)}</p>}
                                    </>
                                )}
                                {!readOnly && (
                                    <div className="event-actions">
                                        <button type="button" id="ev-add" className="btn" aria-disabled={busy || undefined} onClick={addEvent}>
                                            <BothWidths text={SECURITY.addEvent} />
                                        </button>
                                    </div>
                                )}
                                {hasAmortization && (
                                    <div className="filters event-base">
                                        <ComboBox
                                            id="s-base"
                                            tip="amortbase"
                                            readOnly={readOnly}
                                            label={t(LABEL.base)}
                                            options={Object.entries(AMORTIZATION_BASE).map(([value, label]) => ({ value, label: t(label) }))}
                                            value={form.base}
                                            onChange={(value) => set('base', value)}
                                            error={err('base')}
                                            emptyNote=""
                                        />
                                    </div>
                                )}
                            </>
                        )}
                    </div>
                </section>
                {s && <Audit createdBy={s.createdBy} createdAt={s.createdAt} updatedBy={s.updatedBy} updatedAt={s.updatedAt} />}
            </FormBody>
        </Layout>
    );
}
