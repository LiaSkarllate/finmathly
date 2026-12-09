import { useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import { call } from '../../api/call';
import type { CallFailure, Index, IndexInput, IndexValue } from '../../api/types';
import { ActionButton } from '../../components/ActionButton';
import { ComboBox } from '../../components/ComboBox';
import { useDialog } from '../../components/Dialog';
import { Field } from '../../components/Field';
import { FormBody } from '../../components/FormBody';
import { BothWidths } from '../../components/BothWidths';
import { Layout } from '../../components/Layout';
import { useMessages } from '../../components/Messages';
import { Note } from '../../components/Note';
import { Audit, focusFirstInvalid, ReadOnlyGrid, Section, StatusNote } from '../../components/Record';
import { AUDIT_ITEMS, Bar, Skeleton, SkeletonField, SkeletonPairs } from '../../components/Skeleton';
import { ListTable, SkeletonRows, useColumnWidths } from '../../components/RecordList';
import { useGuard, useUnsavedChanges } from '../../components/UnsavedChanges';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { TEXT, VALUE_TYPE } from '../../text/common';
import { AUDIT, chooseText, DISCARD, requiredText } from '../../text/components';
import { checkCode, checkName, sentCode, sentName } from '../../text/inputs';
import { allValuesOf, deleteIndexBody, INDEX, indexDeleted, indexSaved, indexUnchanged, LABEL, VALUE_LIST, VALUES } from '../../text/indexes';
import { pick, type Pair } from '../../text/language';
import { changeFailureText } from '../../text/registry';
import { isId } from '../ids';
import { NotFoundScreen } from '../NotFoundScreen';
import { isConflict, isLocked, mayHaveHappened, takenId, usePending, useRecord, type Pending } from '../registry';
import { VALUE_COLUMNS } from './values';
import { ValueRow } from './ValueRow';
import { codeOf } from '../codes';

export function IndexScreen() {
    const { id } = useParams();
    if (id !== undefined && !isId(id)) return <NotFoundScreen kind="index" />;
    return <IndexRecord key={id ?? 'new'} id={id} />;
}

const BackLink = () => {
    const { t } = usePreferences();
    return <Link to="/indexes">{t(INDEX.backToList)}</Link>;
};

function IndexRecord({ id }: { id?: string }) {
    const { t } = usePreferences();
    const { can } = useSession();
    const { loaded, reload, saved, held, round } = useRecord(id, (key) => registryServiceApi.getIndex(key), INDEX.notLoaded);
    const latest = usePending(id && `${id}|${round}`, () => registryServiceApi.listIndexValues(id!, { limit: 12 }).then((page) => page.items), VALUE_LIST.notLoaded);
    const write = can('registry:write');
    const columns = VALUE_COLUMNS(false);
    const widths = useColumnWidths(columns);

    if (!id) return <IndexBody index={null} onSaved={saved} onReload={reload} />;
    if (loaded.state === 'missing') return <NotFoundScreen kind="index" />;
    if (loaded.state !== 'ready' || latest.state === 'loading') {
        return (
            <Layout heading={codeOf(id) ? <span className="mono">{codeOf(id)}</span> : loaded.state === 'failed' ? t(TEXT.index) : <Bar width="8ch" inline />} path={[TEXT.index, TEXT.indexes]} meta={<BackLink />} minHeight={held} focus={held === undefined ? 'title' : 'none'}>
                {loaded.state !== 'failed' ? (
                    <>
                        <Skeleton>
                            {!write && <Note>{t(INDEX.noWrite)}</Note>}
                            <StatusNote kind="index" locked id="" skeleton />
                            <Section title={TEXT.identification}>
                                {write ? (
                                    <div className="grid">
                                        <SkeletonField label={LABEL.code} />
                                        <SkeletonField label={LABEL.name} />
                                        <SkeletonField label={LABEL.valueType} tip="valuetype" />
                                    </div>
                                ) : (
                                    <SkeletonPairs items={[[LABEL.code], [LABEL.name], [LABEL.valueType, 'valuetype']]} />
                                )}
                            </Section>
                            <Section title={INDEX.latestValues}>
                                <ListTable columns={columns} widths={widths} busy>
                                    <SkeletonRows columns={columns} count={12} />
                                </ListTable>
                                <p className="values-link">
                                    <Bar width="14ch" />
                                </p>
                            </Section>
                            <Section title={AUDIT.title}>
                                <SkeletonPairs items={AUDIT_ITEMS} />
                            </Section>
                        </Skeleton>
                    </>
                ) : (
                    <Note>{t(INDEX.didNotLoad)}</Note>
                )}
            </Layout>
        );
    }
    return <IndexBody index={loaded.record} latest={latest} afterSave={held !== undefined} onSaved={saved} onReload={reload} />;
}

function IndexBody({ index: i, latest, afterSave = false, onSaved, onReload }: { index: Index | null; latest?: Pending<IndexValue[]>; afterSave?: boolean; onSaved(): void; onReload(): void }) {
    const { t } = usePreferences();
    const { can } = useSession();
    const messages = useMessages();
    const ask = useDialog();
    const navigate = useNavigate();
    const { setDirty } = useGuard();
    const write = can('registry:write');
    const editable = write && !i?.locked;
    const start: IndexInput = { code: i?.code ?? '', name: i?.name ?? '', valueType: (i?.valueType ?? '') as IndexInput['valueType'] };
    const [saved] = useState(start);
    const [form, setForm] = useState(start);
    const [errors, setErrors] = useState<Partial<Record<keyof IndexInput, Pair>>>({});
    const [busy, setBusy] = useState(false);
    const [reloadable, setReloadable] = useState(false);
    const [taken, setTaken] = useState<string | null>(null);
    const body = useRef<HTMLDivElement>(null);
    const dirty = editable && JSON.stringify(form) !== JSON.stringify(saved);
    useUnsavedChanges(dirty);

    const codeError = (text: string) => {
        const wrong = checkCode(text, requiredText(LABEL.code));
        return wrong && t(wrong);
    };
    const nameError = (text: string) => {
        const wrong = checkName(text, requiredText(LABEL.name));
        return wrong && t(wrong);
    };
    const showSentCode = () => setForm((before) => (sentCode(before.code) === before.code ? before : { ...before, code: sentCode(before.code) }));
    const set = <K extends keyof IndexInput>(key: K, value: IndexInput[K]) => {
        setForm((before) => ({ ...before, [key]: value }));
        if (errors[key]) setErrors((before) => ({ ...before, [key]: undefined }));
    };

    const save = async () => {
        if (busy) return;
        const found: Partial<Record<keyof IndexInput, Pair>> = {};
        const wrongCode = checkCode(form.code, requiredText(LABEL.code));
        if (wrongCode) found.code = wrongCode;
        const wrongName = checkName(form.name, requiredText(LABEL.name));
        if (wrongName) found.name = wrongName;
        if (!form.valueType) found.valueType = chooseText(LABEL.valueType);
        setErrors(found);
        if (Object.values(found).some(Boolean)) return focusFirstInvalid(body.current);
        messages.clear();
        setBusy(true);
        const input: IndexInput = { code: sentCode(form.code), name: sentName(form.name), valueType: form.valueType };
        try {
            const answer = await call(() => (i ? registryServiceApi.replaceIndex(i.id, input, i.version) : registryServiceApi.createIndex(input)));
            setDirty(false);
            const unchanged = i && answer.version === i.version;
            messages.show({
                level: 'info',
                text: (language) => pick(language, unchanged ? indexUnchanged(answer.code) : indexSaved(answer.code)),
            });
            if (i) onSaved();
            else navigate(`/indexes/${answer.id}`, { replace: true });
        } catch (failure) {
            const why = failure as CallFailure;
            if (isConflict(why) || (i && mayHaveHappened(why))) setReloadable(true);
            setTaken(takenId(why, 'indexId'));
            messages.show({ level: 'error', text: (language) => changeFailureText('indexSaved', why, language, { isNew: !i }) });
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
                body: INDEX.reloadReplaces,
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
        if (!i) return;
        const answer = await ask({
            title: INDEX.deleteTitle,
            body: deleteIndexBody(i.code),
            confirm: INDEX.delete,
            cancel: INDEX.keep,
            waiting: TEXT.deleting,
            stillWaiting: TEXT.stillDeleting,
            action: () => call(() => registryServiceApi.deleteIndex(i.id)),
        });
        if (!answer.confirmed) return;
        if (answer.failure) {
            messages.show({ level: 'error', text: (language) => changeFailureText('indexDeleted', answer.failure as CallFailure, language) });
            if (mayHaveHappened(answer.failure as CallFailure)) {
                setDirty(false);
                navigate('/indexes', { replace: true });
                return;
            }
            if (isLocked(answer.failure as CallFailure)) {
                setDirty(false);
                onReload();
            }
            return;
        }
        setDirty(false);
        messages.show({ level: 'info', text: (language) => pick(language, indexDeleted(i.code)) });
        navigate('/indexes', { replace: true });
    };

    const error = (key: keyof IndexInput) => (errors[key] ? t(errors[key]!) : undefined);

    return (
        <Layout
            heading={i ? <span className="mono">{i.code}</span> : t(INDEX.new)}
            path={i ? [i.code, TEXT.indexes] : [INDEX.new, TEXT.indexes]}
            focus={afterSave ? 'action' : 'title'}
            meta={<BackLink />}
            actions={
                editable ? (
                    <>
                        {taken ? (
                            <button type="button" className="btn" onClick={() => navigate(`/indexes/${taken}`)}>
                                <BothWidths text={INDEX.openTaken} />
                            </button>
                        ) : (
                            reloadable && (
                                <button type="button" className="btn" aria-disabled={busy || undefined} onClick={reload}>
                                    <BothWidths text={INDEX.reload} />
                                </button>
                            )
                        )}
                        <ActionButton primary busy={busy} label={INDEX.save} waiting={TEXT.saving} stillWaiting={TEXT.stillSaving} onClick={save} />
                    </>
                ) : undefined
            }
        >
            <FormBody ref={body} saving={busy}>
                {i && !write && <Note>{t(INDEX.noWrite)}</Note>}
                {i && <StatusNote kind="index" locked={i.locked} id={i.id} hasSecurities={i.locked} />}
                <Section title={TEXT.identification}>
                    {editable ? (
                        <div className="grid">
                            <Field id="i-code" kind="text" mono label={t(LABEL.code)} text={form.code} onText={(value) => set('code', value)} onLeave={showSentCode} error={error('code')} check={codeError} />
                            <Field id="i-name" kind="text" label={t(LABEL.name)} text={form.name} onText={(value) => set('name', value)} error={error('name')} check={nameError} />
                            <ComboBox
                                id="i-type"
                                tip="valuetype"
                                label={t(LABEL.valueType)}
                                options={Object.entries(VALUE_TYPE).map(([value, label]) => ({ value, label: t(label) }))}
                                value={form.valueType}
                                onChange={(value) => set('valueType', value as IndexInput['valueType'])}
                                error={error('valueType')}
                                emptyNote=""
                            />
                        </div>
                    ) : (
                        i && (
                            <ReadOnlyGrid
                                items={[
                                    { label: t(LABEL.code), value: <span className="mono">{i.code}</span> },
                                    { label: t(LABEL.name), value: i.name },
                                    { label: t(LABEL.valueType), value: t(VALUE_TYPE[i.valueType]), tip: 'valuetype' },
                                ]}
                            />
                        )
                    )}
                </Section>
                {i && latest ? (
                    <LatestValues index={i} values={latest} />
                ) : (
                    <Section title={VALUES}>
                        <Note>{t(INDEX.valuesAfterSave)}</Note>
                    </Section>
                )}
                {i && <Audit createdBy={i.createdBy} createdAt={i.createdAt} updatedBy={i.updatedBy} updatedAt={i.updatedAt} />}
                {i && editable && (
                    <div className="del-zone">
                        <button type="button" className="btn" aria-disabled={busy || undefined} onClick={remove}>
                            <BothWidths text={INDEX.delete} />
                        </button>
                    </div>
                )}
            </FormBody>
        </Layout>
    );
}

function LatestValues({ index: i, values }: { index: Index; values: Pending<IndexValue[]> }) {
    const { t } = usePreferences();
    const columns = VALUE_COLUMNS(false);
    const widths = useColumnWidths(columns);

    return (
        <Section title={INDEX.latestValues}>
            {values.state !== 'ready' ? (
                <Note>{t(VALUE_LIST.didNotLoad)}</Note>
            ) : values.value.length ? (
                <ListTable columns={columns} widths={widths}>
                    {values.value.map((value) => (
                        <ValueRow key={value.referenceDate} value={value} valueType={i.valueType} />
                    ))}
                </ListTable>
            ) : (
                <Note>{t(VALUE_LIST.noValues)}</Note>
            )}
            <p className="values-link">
                <Link to={`/indexes/${i.id}/values`}>{t(allValuesOf(i.code))}</Link>
            </p>
        </Section>
    );
}
