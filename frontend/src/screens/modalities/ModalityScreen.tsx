import { useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import { call } from '../../api/call';
import type { CallFailure, Modality, ModalityInput } from '../../api/types';
import { ActionButton } from '../../components/ActionButton';
import { ComboBox } from '../../components/ComboBox';
import { useDialog } from '../../components/Dialog';
import { Field } from '../../components/Field';
import { FormBody } from '../../components/FormBody';
import { BothWidths } from '../../components/BothWidths';
import { Layout } from '../../components/Layout';
import { useMessages } from '../../components/Messages';
import { Note } from '../../components/Note';
import { Audit, Checkbox, focusFirstInvalid, ReadOnlyGrid, Section, StatusNote } from '../../components/Record';
import { AUDIT_ITEMS, Bar, Skeleton, SkeletonField, SkeletonPairs } from '../../components/Skeleton';
import { useGuard, useUnsavedChanges } from '../../components/UnsavedChanges';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { CATEGORY, CUT_RULE, DAY_COUNT, EVENT_TYPE, INDEX_APPLICATION, TEXT } from '../../text/common';
import { AUDIT, chooseText, clearedText, DISCARD, requiredText, type Lost } from '../../text/components';
import { checkCode, checkName, sentCode, sentName } from '../../text/inputs';
import type { TipKey } from '../../text/tips';
import { pick, type Pair } from '../../text/language';
import { atLeastPlaces, atMostPlaces, chooseDayCount, DAY_COUNT_OF, deleteModalityBody, LABEL, MODALITY, modalityDeleted, modalitySaved, modalityUnchanged, SECTIONS } from '../../text/modalities';
import { changeFailureText } from '../../text/registry';
import { cutRuleText, inputLimitText } from '../../text/rules';
import { isId } from '../ids';
import { NotFoundScreen } from '../NotFoundScreen';
import { isConflict, isLocked, mayHaveHappened, takenId, useRecord } from '../registry';
import { codeOf } from '../codes';

type EventKey = 'allowsInterestPayment' | 'allowsAmortization' | 'allowsInterestCapitalization';
const EVENTS: [EventKey, string][] = [
    ['allowsInterestPayment', 'INTEREST_PAYMENT'],
    ['allowsAmortization', 'AMORTIZATION'],
    ['allowsInterestCapitalization', 'INTEREST_CAPITALIZATION'],
];

interface Form {
    code: string;
    name: string;
    category: string;
    hasContractualRate: boolean;
    indexFactorApplication: string;
    contractualRateDayCountConvention: string;
    marketRateDayCountConvention: string;
    inputDecimalPlaces: string;
    intermediateCutRule: string;
    intermediateDecimalPlaces: string;
    outputCutRule: string;
    outputDecimalPlaces: string;
    allowsInterestPayment: boolean;
    allowsAmortization: boolean;
    allowsInterestCapitalization: boolean;
}

const EMPTY: Form = {
    code: '', name: '', category: '', hasContractualRate: false, indexFactorApplication: '', contractualRateDayCountConvention: '', marketRateDayCountConvention: '',
    inputDecimalPlaces: '', intermediateCutRule: '', intermediateDecimalPlaces: '', outputCutRule: '', outputDecimalPlaces: '',
    allowsInterestPayment: false, allowsAmortization: false, allowsInterestCapitalization: false,
};

const formOf = (m: Modality): Form => ({
    code: m.code,
    name: m.name,
    category: m.category,
    hasContractualRate: m.hasContractualRate,
    indexFactorApplication: m.indexFactorApplication ?? '',
    contractualRateDayCountConvention: m.contractualRateDayCountConvention ?? '',
    marketRateDayCountConvention: m.marketRateDayCountConvention ?? '',
    inputDecimalPlaces: m.inputDecimalPlaces === null ? '' : String(m.inputDecimalPlaces),
    intermediateCutRule: m.intermediateCutRule,
    intermediateDecimalPlaces: m.intermediateDecimalPlaces === null ? '' : String(m.intermediateDecimalPlaces),
    outputCutRule: m.outputCutRule,
    outputDecimalPlaces: m.outputDecimalPlaces === null ? '' : String(m.outputDecimalPlaces),
    allowsInterestPayment: m.allowsInterestPayment,
    allowsAmortization: m.allowsAmortization,
    allowsInterestCapitalization: m.allowsInterestCapitalization,
});

const hasInterest = (f: Pick<Form, 'category' | 'hasContractualRate' | 'indexFactorApplication'>) =>
    !((f.category === 'FIXED_RATE' && !f.hasContractualRate) || (f.category === 'FLOATING_RATE' && f.indexFactorApplication === 'OUTSTANDING_FACE_VALUE'));

const LEAST_INPUT_PLACES = 2;
// The working precision of every calculation (README 2.5.3).
const MOST_CUT_PLACES = 34;

function placesError(text: string, required: boolean, label: Pair, least = 0, most = Infinity): Pair | undefined {
    const trimmed = text.trim();
    if (!trimmed) return required ? requiredText(label) : undefined;
    if (!/^\d+$/.test(trimmed)) return MODALITY.wholePlaces;
    if (Number(trimmed) < least) return atLeastPlaces(least);
    if (Number(trimmed) > most) return atMostPlaces(most);
    return undefined;
}

export function ModalityScreen() {
    const { id } = useParams();
    if (id !== undefined && !isId(id)) return <NotFoundScreen kind="modality" />;
    return <ModalityRecord key={id ?? 'new'} id={id} />;
}

function ModalityRecord({ id }: { id?: string }) {
    const { t } = usePreferences();
    const { can } = useSession();
    const { loaded, reload, saved, held } = useRecord(id, (key) => registryServiceApi.getModality(key), TEXT.modalityNotLoaded);
    const write = can('registry:write');

    if (!id) return <ModalityForm modality={null} onSaved={saved} onReload={reload} />;
    if (loaded.state === 'missing') return <NotFoundScreen kind="modality" />;
    if (loaded.state !== 'ready') {
        return (
            <Layout
                heading={codeOf(id) ? <span className="mono">{codeOf(id)}</span> : loaded.state === 'failed' ? t(TEXT.modality) : <Bar width="8ch" inline />}
                path={[TEXT.modality, TEXT.modalities]}
                meta={<BackLink />}
                minHeight={held}
                focus={held === undefined ? 'title' : 'none'}
            >
                {loaded.state === 'loading' ? <ModalitySkeleton write={write} /> : <Note>{t(MODALITY.didNotLoad)}</Note>}
            </Layout>
        );
    }
    const modality = loaded.record;
    if (modality.locked || !write) return <ModalityView modality={modality} />;
    return <ModalityForm modality={modality} afterSave={held !== undefined} onSaved={saved} onReload={reload} />;
}

function ModalitySkeleton({ write }: { write: boolean }) {
    const { t } = usePreferences();
    const part = (labels: ([Pair, TipKey?] | null)[]) =>
        write ? (
            <div className="grid">
                {labels.map((label, k) => (
                    <SkeletonField key={k} label={label ? label[0] : null} tip={label?.[1]} />
                ))}
            </div>
        ) : (
            <SkeletonPairs items={labels} />
        );
    return (
        <Skeleton>
            {!write && <Note>{t(MODALITY.noWrite)}</Note>}
            <StatusNote kind="modality" locked id="" skeleton />
            <Section title={SECTIONS.identification}>{part([[LABEL.code], [LABEL.name], [LABEL.category, 'category']])}</Section>
            <Section title={SECTIONS.remuneration}>{part([[MODALITY.hasContractualRate, 'contract'], null])}</Section>
            <Section title={SECTIONS.dayCount} tip="daycount">
                {part([null, null])}
            </Section>
            <Section title={SECTIONS.limitAndCuts}>{part([[LABEL.input, 'input'], [LABEL.intermediate, 'inter'], [LABEL.output, 'output']])}</Section>
            <Section title={SECTIONS.events} tip="eventtype">
                {part([[MODALITY.eventTypes]])}
            </Section>
            <Section title={AUDIT.title}>
                <SkeletonPairs items={AUDIT_ITEMS} />
            </Section>
        </Skeleton>
    );
}

const BackLink = () => {
    const { t } = usePreferences();
    return <Link to="/modalities">{t(MODALITY.backToList)}</Link>;
};

function ModalityView({ modality: m }: { modality: Modality }) {
    const { t, language } = usePreferences();
    const { can } = useSession();
    const day = (value: string | null) => (value ? t(DAY_COUNT[value]) : '');
    const fixed = m.category === 'FIXED_RATE';
    return (
        <Layout heading={<span className="mono">{m.code}</span>} path={[m.code, TEXT.modalities]} meta={<BackLink />}>
            {!can('registry:write') && <Note>{t(MODALITY.noWrite)}</Note>}
            <StatusNote kind="modality" locked={m.locked} id={m.id} />
            <Section title={SECTIONS.identification}>
                <ReadOnlyGrid
                    items={[
                        { label: t(LABEL.code), value: <span className="mono">{m.code}</span> },
                        { label: t(LABEL.name), value: m.name },
                        { label: t(LABEL.category), value: t(CATEGORY[m.category]), tip: 'category' },
                    ]}
                />
            </Section>
            <Section title={SECTIONS.remuneration}>
                <ReadOnlyGrid
                    items={[
                        fixed
                            ? { label: t(MODALITY.hasContractualRate), value: t(m.hasContractualRate ? MODALITY.yes : MODALITY.no), tip: 'contract' as const }
                            : { label: t(MODALITY.hasContractualRate), value: t(m.category === 'HYBRID' ? MODALITY.hybridHasRate : MODALITY.floatingHasNoRate), note: true },
                        fixed || !m.indexFactorApplication
                            ? { label: t(LABEL.indexApplication), value: t(MODALITY.fixedHasNoApplication), note: true }
                            : { label: t(LABEL.indexApplication), value: t(INDEX_APPLICATION[m.indexFactorApplication]), tip: 'indexapp' as const },
                    ]}
                />
            </Section>
            <Section title={SECTIONS.dayCount} tip="daycount">
                <ReadOnlyGrid
                    items={[
                        m.hasContractualRate
                            ? { label: t(LABEL.contractualDayCount), value: day(m.contractualRateDayCountConvention), tip: fixed ? undefined : ('contract' as const) }
                            : { label: t(LABEL.contractualDayCount), value: t(MODALITY.noContractualDayCount), note: true },
                        fixed
                            ? { label: t(LABEL.marketDayCount), value: day(m.marketRateDayCountConvention), tip: 'rate' as const }
                            : { label: t(LABEL.marketDayCount), value: t(MODALITY.marketDayCountOnlyFixed), note: true },
                    ]}
                />
            </Section>
            <Section title={SECTIONS.limitAndCuts}>
                <ReadOnlyGrid
                    items={[
                        { label: t(LABEL.input), value: inputLimitText(m.inputDecimalPlaces, language), tip: 'input' },
                        { label: t(LABEL.intermediate), value: cutRuleText(m.intermediateCutRule, m.intermediateDecimalPlaces, language), tip: 'inter' },
                        { label: t(LABEL.output), value: cutRuleText(m.outputCutRule, m.outputDecimalPlaces, language), tip: 'output' },
                    ]}
                />
            </Section>
            <Section title={SECTIONS.events} tip="eventtype">
                <ReadOnlyGrid
                    items={[
                        {
                            label: t(MODALITY.eventTypes),
                            value: EVENTS.filter(([key]) => m[key]).map(([, type]) => t(EVENT_TYPE[type])).join(', ') || t(MODALITY.noEventType),
                        },
                    ]}
                />
            </Section>
            <Audit createdBy={m.createdBy} createdAt={m.createdAt} updatedBy={m.updatedBy} updatedAt={m.updatedAt} />
        </Layout>
    );
}

function ModalityForm({ modality: m, afterSave = false, onSaved, onReload }: { modality: Modality | null; afterSave?: boolean; onSaved(): void; onReload(): void }) {
    const { t } = usePreferences();
    const messages = useMessages();
    const ask = useDialog();
    const navigate = useNavigate();
    const { setDirty } = useGuard();
    const start = m ? formOf(m) : EMPTY;
    const [saved] = useState(start);
    const [form, setForm] = useState(start);
    const [errors, setErrors] = useState<Partial<Record<keyof Form, Pair>>>({});
    const [busy, setBusy] = useState(false);
    const [reloadable, setReloadable] = useState(false);
    const [taken, setTaken] = useState<string | null>(null);
    const body = useRef<HTMLDivElement>(null);
    const dirty = JSON.stringify(form) !== JSON.stringify(saved);
    useUnsavedChanges(dirty);

    const fixed = form.category === 'FIXED_RATE';
    const hasContract = form.category === 'HYBRID' ? true : form.category === 'FLOATING_RATE' ? false : form.hasContractualRate;
    const interestShown = !!form.category && !(form.category === 'FLOATING_RATE' && !form.indexFactorApplication);
    const interest = hasInterest({ ...form, hasContractualRate: hasContract });
    // A fixed-rate modality without a contractual rate has no contractual remuneration, so it allows no event (README 2.1.12).
    const remuneration = !(fixed && !hasContract);
    const intermediateCut = !!form.intermediateCutRule && form.intermediateCutRule !== 'NONE';
    const outputCut = !!form.outputCutRule && form.outputCutRule !== 'NONE';

    const set = <K extends keyof Form>(key: K, value: Form[K]) => {
        setForm((before) => ({ ...before, [key]: value }));
        if (errors[key]) setErrors((before) => ({ ...before, [key]: undefined }));
    };

    const chooseCategory = async (next: string) => {
        const previous = form.category;
        const lost: Lost[] = [];
        if (previous) {
            if (next === 'FIXED_RATE' && form.indexFactorApplication) lost.push({ names: MODALITY.lostIndexApplication, feminine: true });
            if (next !== 'FIXED_RATE' && form.marketRateDayCountConvention) lost.push({ names: DAY_COUNT_OF.market, feminine: true });
            if (next === 'FLOATING_RATE' && form.contractualRateDayCountConvention) lost.push({ names: DAY_COUNT_OF.contractual, feminine: true });
        }
        if (lost.length) {
            const answer = await ask({
                title: MODALITY.changeCategoryTitle,
                body: clearedText(lost),
                confirm: MODALITY.changeCategory,
                cancel: MODALITY.keepCategory,
            });
            if (!answer.confirmed) return false;
        }
        setForm((before) => ({
            ...before,
            category: next,
            hasContractualRate: next === 'HYBRID' ? true : next === 'FLOATING_RATE' ? false : before.hasContractualRate,
            indexFactorApplication: next === 'FIXED_RATE' ? '' : before.indexFactorApplication,
            marketRateDayCountConvention: next === 'FIXED_RATE' ? before.marketRateDayCountConvention : '',
            contractualRateDayCountConvention: next === 'FLOATING_RATE' ? '' : before.contractualRateDayCountConvention,
        }));
        setErrors((before) => ({ ...before, category: undefined }));
        return true;
    };

    const validate = () => {
        const found: Partial<Record<keyof Form, Pair>> = {};
        const wrongCode = checkCode(form.code, requiredText(LABEL.code));
        if (wrongCode) found.code = wrongCode;
        const wrongName = checkName(form.name, requiredText(LABEL.name));
        if (wrongName) found.name = wrongName;
        if (!form.category) found.category = chooseText(LABEL.category);
        if (form.category && !fixed && !form.indexFactorApplication) found.indexFactorApplication = chooseText(LABEL.indexApplication);
        if (form.category && hasContract && !form.contractualRateDayCountConvention) found.contractualRateDayCountConvention = chooseDayCount(DAY_COUNT_OF.contractual);
        if (fixed && !form.marketRateDayCountConvention) found.marketRateDayCountConvention = chooseDayCount(DAY_COUNT_OF.market);
        const input = placesError(form.inputDecimalPlaces, false, LABEL.input, LEAST_INPUT_PLACES);
        if (input) found.inputDecimalPlaces = input;
        if (!form.intermediateCutRule) found.intermediateCutRule = chooseText(LABEL.intermediate);
        const intermediate = intermediateCut && placesError(form.intermediateDecimalPlaces, true, LABEL.intermediatePlaces, 0, MOST_CUT_PLACES);
        if (intermediate) found.intermediateDecimalPlaces = intermediate;
        if (!form.outputCutRule) found.outputCutRule = chooseText(LABEL.output);
        const output = outputCut && placesError(form.outputDecimalPlaces, true, LABEL.outputPlaces, 0, MOST_CUT_PLACES);
        if (output) found.outputDecimalPlaces = output;
        setErrors(found);
        return !Object.values(found).some(Boolean);
    };

    const save = async () => {
        if (busy) return;
        if (!validate()) return focusFirstInvalid(body.current);
        messages.clear();
        const input: ModalityInput = {
            code: sentCode(form.code),
            name: sentName(form.name),
            category: form.category as ModalityInput['category'],
            indexFactorApplication: fixed ? null : (form.indexFactorApplication as ModalityInput['indexFactorApplication']),
            hasContractualRate: hasContract,
            contractualRateDayCountConvention: hasContract ? (form.contractualRateDayCountConvention as ModalityInput['contractualRateDayCountConvention']) : null,
            marketRateDayCountConvention: fixed ? (form.marketRateDayCountConvention as ModalityInput['marketRateDayCountConvention']) : null,
            inputDecimalPlaces: form.inputDecimalPlaces.trim() ? Number(form.inputDecimalPlaces) : null,
            intermediateCutRule: form.intermediateCutRule as ModalityInput['intermediateCutRule'],
            intermediateDecimalPlaces: intermediateCut ? Number(form.intermediateDecimalPlaces) : null,
            outputCutRule: form.outputCutRule as ModalityInput['outputCutRule'],
            outputDecimalPlaces: outputCut ? Number(form.outputDecimalPlaces) : null,
            allowsInterestPayment: interest && form.allowsInterestPayment,
            allowsAmortization: remuneration && form.allowsAmortization,
            allowsInterestCapitalization: interest && form.allowsInterestCapitalization,
        };
        setBusy(true);
        try {
            const answer = await call(() => (m ? registryServiceApi.replaceModality(m.id, input, m.version) : registryServiceApi.createModality(input)));
            setDirty(false);
            const unchanged = m && answer.version === m.version;
            messages.show({
                level: 'info',
                text: (language) => pick(language, unchanged ? modalityUnchanged(answer.code) : modalitySaved(answer.code)),
            });
            if (m) onSaved();
            else navigate(`/modalities/${answer.id}`, { replace: true });
        } catch (failure) {
            const why = failure as CallFailure;
            if (isConflict(why) || (m && mayHaveHappened(why))) setReloadable(true);
            setTaken(takenId(why, 'modalityId'));
            messages.show({ level: 'error', text: (language) => changeFailureText('modalitySaved', why, language, { isNew: !m }) });
            if (isLocked(why)) {
                setDirty(false);
                onReload();
            }
        } finally {
            setBusy(false);
        }
    };

    const reload = async () => {
        if (busy) return;
        if (dirty) {
            const answer = await ask({
                title: DISCARD.title,
                body: MODALITY.reloadReplaces,
                confirm: DISCARD.confirm,
                cancel: DISCARD.cancel,
            });
            if (!answer.confirmed) return;
        }
        setDirty(false);
        messages.clear();
        onReload();
    };

    const remove = async () => {
        if (busy) return;
        if (!m) return;
        const answer = await ask({
            title: MODALITY.deleteTitle,
            body: deleteModalityBody(m.code),
            confirm: MODALITY.delete,
            cancel: TEXT.keepModality,
            waiting: TEXT.deleting,
            stillWaiting: TEXT.stillDeleting,
            action: () => call(() => registryServiceApi.deleteModality(m.id)),
        });
        if (!answer.confirmed) return;
        if (answer.failure) {
            messages.show({ level: 'error', text: (language) => changeFailureText('modalityDeleted', answer.failure as CallFailure, language) });
            if (mayHaveHappened(answer.failure as CallFailure)) {
                setDirty(false);
                navigate('/modalities', { replace: true });
                return;
            }
            if (isLocked(answer.failure as CallFailure)) {
                setDirty(false);
                onReload();
            }
            return;
        }
        setDirty(false);
        messages.show({ level: 'info', text: (language) => pick(language, modalityDeleted(m.code)) });
        navigate('/modalities', { replace: true });
    };

    const options = (pairs: Record<string, Pair>, leave: string[] = []) =>
        Object.entries(pairs)
            .filter(([value]) => !leave.includes(value))
            .map(([value, label]) => ({ value, label: t(label) }));
    const error = (key: keyof Form) => (errors[key] ? t(errors[key]!) : undefined);
    const codeError = (text: string) => {
        const wrong = checkCode(text, requiredText(LABEL.code));
        return wrong && t(wrong);
    };
    const nameError = (text: string) => {
        const wrong = checkName(text, requiredText(LABEL.name));
        return wrong && t(wrong);
    };
    const showSentCode = () => setForm((before) => (sentCode(before.code) === before.code ? before : { ...before, code: sentCode(before.code) }));
    const places = (required: boolean, label: Pair, least?: number, most?: number) => (text: string) => {
        const found = placesError(text, required, label, least, most);
        return found && t(found);
    };
    const chooseFirst = <Note>{t(MODALITY.categoryFirst)}</Note>;

    return (
        <Layout
            heading={m ? <span className="mono">{m.code}</span> : t(MODALITY.new)}
            path={m ? [m.code, TEXT.modalities] : [MODALITY.new, TEXT.modalities]}
            focus={afterSave ? 'action' : 'title'}
            meta={<BackLink />}
            actions={
                <>
                    {taken ? (
                        <button type="button" className="btn" onClick={() => navigate(`/modalities/${taken}`)}>
                            <BothWidths text={MODALITY.openTaken} />
                        </button>
                    ) : (
                        reloadable && (
                            <button type="button" className="btn" aria-disabled={busy || undefined} onClick={reload}>
                                <BothWidths text={MODALITY.reload} />
                            </button>
                        )
                    )}
                    <ActionButton primary busy={busy} label={MODALITY.save} waiting={TEXT.saving} stillWaiting={TEXT.stillSaving} onClick={save} />
                </>
            }
        >
            <FormBody ref={body} saving={busy}>
                {m && <StatusNote kind="modality" locked={false} id={m.id} />}
                <Section title={SECTIONS.identification}>
                    <div className="grid">
                        <Field id="m-code" kind="text" mono label={t(LABEL.code)} text={form.code} onText={(value) => set('code', value)} onLeave={showSentCode} error={error('code')} check={codeError} />
                        <Field id="m-name" kind="text" label={t(LABEL.name)} text={form.name} onText={(value) => set('name', value)} error={error('name')} check={nameError} />
                        <ComboBox
                            id="m-cat"
                            tip="category"
                            label={t(LABEL.category)}
                            options={options(CATEGORY)}
                            value={form.category}
                            onChange={chooseCategory}
                            error={error('category')}
                            emptyNote=""
                        />
                    </div>
                </Section>
                <Section title={SECTIONS.remuneration}>
                    <div className="grid">
                        {!form.category ? (
                            chooseFirst
                        ) : (
                            <>
                                {fixed ? (
                                    <Checkbox id="m-contract" label={t(MODALITY.hasContractualRate)} tip="contract" checked={form.hasContractualRate} onChange={(value) => set('hasContractualRate', value)} />
                                ) : (
                                    <Note>{t(form.category === 'HYBRID' ? MODALITY.hybridHasRate : MODALITY.floatingHasNoRate)}</Note>
                                )}
                                {fixed ? (
                                    <Note>{t(MODALITY.fixedHasNoApplication)}</Note>
                                ) : (
                                    <ComboBox
                                        id="m-app"
                                        tip="indexapp"
                                        label={t(LABEL.indexApplication)}
                                        options={options(INDEX_APPLICATION)}
                                        value={form.indexFactorApplication}
                                        onChange={(value) => set('indexFactorApplication', value)}
                                        error={error('indexFactorApplication')}
                                        emptyNote=""
                                    />
                                )}
                            </>
                        )}
                    </div>
                </Section>
                <Section title={SECTIONS.dayCount} tip="daycount">
                    <div className="grid">
                        {!form.category ? (
                            chooseFirst
                        ) : (
                            <>
                                {hasContract ? (
                                    <ComboBox
                                        id="m-cr"
                                        tip={fixed ? undefined : 'contract'}
                                        label={t(LABEL.contractualDayCount)}
                                        options={options(DAY_COUNT)}
                                        value={form.contractualRateDayCountConvention}
                                        onChange={(value) => set('contractualRateDayCountConvention', value)}
                                        error={error('contractualRateDayCountConvention')}
                                        emptyNote=""
                                    />
                                ) : (
                                    <Note>{t(MODALITY.noContractualDayCount)}</Note>
                                )}
                                {fixed ? (
                                    <ComboBox
                                        id="m-mr"
                                        tip="rate"
                                        label={t(LABEL.marketDayCount)}
                                        options={options(DAY_COUNT, ['BUSINESS_SEMIANNUAL'])}
                                        value={form.marketRateDayCountConvention}
                                        onChange={(value) => set('marketRateDayCountConvention', value)}
                                        error={error('marketRateDayCountConvention')}
                                        emptyNote=""
                                    />
                                ) : (
                                    <Note>{t(MODALITY.marketDayCountOnlyFixed)}</Note>
                                )}
                            </>
                        )}
                    </div>
                </Section>
                <Section title={SECTIONS.limitAndCuts}>
                    <div className="grid">
                        <Field
                            id="m-in"
                            tip="input"
                            label={t(LABEL.input)}
                            text={form.inputDecimalPlaces}
                            onText={(value) => set('inputDecimalPlaces', value)}
                            error={error('inputDecimalPlaces')}
                            check={places(false, LABEL.input, LEAST_INPUT_PLACES)}
                            note={t(MODALITY.inputNote)}
                        />
                        <div />
                        <ComboBox
                            id="m-ir"
                            tip="inter"
                            label={t(LABEL.intermediate)}
                            options={options(CUT_RULE)}
                            value={form.intermediateCutRule}
                            onChange={(value) => set('intermediateCutRule', value)}
                            error={error('intermediateCutRule')}
                            emptyNote=""
                        />
                        {intermediateCut ? (
                            <Field id="m-ip" label={t(LABEL.intermediatePlaces)} text={form.intermediateDecimalPlaces} onText={(value) => set('intermediateDecimalPlaces', value)} error={error('intermediateDecimalPlaces')} check={places(true, LABEL.intermediatePlaces, 0, MOST_CUT_PLACES)} />
                        ) : form.intermediateCutRule === 'NONE' ? (
                            <Note>{t(MODALITY.uncut)}</Note>
                        ) : (
                            <div />
                        )}
                        <ComboBox
                            id="m-or"
                            tip="output"
                            label={t(LABEL.output)}
                            options={options(CUT_RULE)}
                            value={form.outputCutRule}
                            onChange={(value) => set('outputCutRule', value)}
                            error={error('outputCutRule')}
                            emptyNote=""
                        />
                        {outputCut ? (
                            <Field id="m-op" label={t(LABEL.outputPlaces)} text={form.outputDecimalPlaces} onText={(value) => set('outputDecimalPlaces', value)} error={error('outputDecimalPlaces')} check={places(true, LABEL.outputPlaces, 0, MOST_CUT_PLACES)} />
                        ) : form.outputCutRule === 'NONE' ? (
                            <Note>{t(MODALITY.uncut)}</Note>
                        ) : (
                            <div />
                        )}
                    </div>
                </Section>
                <Section title={SECTIONS.events} tip="eventtype">
                    <div className="grid">
                        {!form.category ? (
                            chooseFirst
                        ) : form.category === 'FLOATING_RATE' && !form.indexFactorApplication ? (
                            <Note>{t(MODALITY.applicationFirst)}</Note>
                        ) : (
                            <>
                                {EVENTS.filter(([key]) => interest || (remuneration && key === 'allowsAmortization')).map(([key, type]) => (
                                    <Checkbox key={key} id={`m-${key}`} label={t(EVENT_TYPE[type])} checked={form[key]} onChange={(value) => set(key, value)} />
                                ))}
                                {interestShown && !interest && (
                                    <Note>{t(fixed ? MODALITY.fixedHasNoRemuneration : MODALITY.floatingHasNoInterest)}</Note>
                                )}
                            </>
                        )}
                    </div>
                </Section>
                {m && <Audit createdBy={m.createdBy} createdAt={m.createdAt} updatedBy={m.updatedBy} updatedAt={m.updatedAt} />}
                {m && (
                    <div className="del-zone">
                        <button type="button" className="btn" aria-disabled={busy || undefined} onClick={remove}>
                            <BothWidths text={MODALITY.delete} />
                        </button>
                    </div>
                )}
            </FormBody>
        </Layout>
    );
}
