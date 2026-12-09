import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import { call } from '../../api/call';
import type { CallFailure, Security, SecuritySnapshot, SecurityVersionSummary } from '../../api/types';
import { TipButton } from '../../components/ConceptTip';
import { Layout } from '../../components/Layout';
import { useMessages } from '../../components/Messages';
import { Note } from '../../components/Note';
import type { ReadOnlyItem } from '../../components/ReadOnly';
import { ReadOnlyGrid } from '../../components/Record';
import { blockLabels } from '../../components/RecordList';
import { formatDate, formatDateTime, formatDecimal, formatPercent } from '../../format/format';
import { usePreferences } from '../../preferences/Preferences';
import { AMORTIZATION_BASE, EVENT_TYPE, TEXT } from '../../text/common';
import { pick, type Language, type Pair } from '../../text/language';
import { readFailureText, RELOAD } from '../../text/registry';
import type { TipKey } from '../../text/tips';
import { eventsDifferText, LABEL, noVersionText, SECTION, SECURITY, SECURITY_NOTES, VERSION_HISTORY, wasIndexText, wasText } from '../../text/securities';
import { isId } from '../ids';
import { NotFoundScreen } from '../NotFoundScreen';
import { useRecord } from '../registry';
import { ModalityRulesView } from './common';
import { codeOf } from '../codes';

export function SecurityHistoryScreen() {
    const { id } = useParams();
    return isId(id) ? <SecurityHistory key={id} id={id} /> : <NotFoundScreen kind="security" />;
}

function SecurityHistory({ id }: { id: string }) {
    const { t, language } = usePreferences();
    const [params] = useSearchParams();
    const version = params.get('version');
    const navigate = useNavigate();
    const messages = useMessages();
    const { loaded } = useRecord(id, (key) => registryServiceApi.getSecurity(key), SECURITY.notLoaded);
    const [versions, setVersions] = useState<SecurityVersionSummary[] | 'failed' | null>(null);

    useEffect(() => {
        let current = true;
        call(() => registryServiceApi.listSecurityVersions(id)).then(
            (list) => current && setVersions([...list].sort((a, b) => b.version - a.version)),
            (failure: CallFailure) => {
                if (!current) return;
                setVersions('failed');
                if (failure.kind === 'problem' && failure.problem.status === 404) return;
                messages.show({ level: 'error', text: (lang) => readFailureText(VERSION_HISTORY.notLoaded, failure, RELOAD, lang) });
            },
        );
        return () => {
            current = false;
        };
    }, [id, messages]);

    if (loaded.state === 'missing') return <NotFoundScreen kind="security" />;
    const waiting = versions === null || loaded.state === 'loading';
    const s: Security | null = loaded.state === 'ready' && !waiting ? loaded.record : null;
    const open = version && /^[1-9]\d*$/.test(version) ? Number(version) : null;
    const when = (at: string) => {
        const moment = formatDateTime(at, language);
        return `${moment.date} ${moment.time}`;
    };
    const path = `/securities/${id}/versions`;
    const code = s?.code ?? codeOf(id);

    return (
        <Layout
            title={SECURITY.versionHistory}
            path={code ? [SECURITY.versionHistory, code, TEXT.securities] : [SECURITY.versionHistory, TEXT.securities]}
            meta={
                <>
                    {code ? <span className="mono">{code}</span> : loaded.state === 'failed' ? t(TEXT.security) : <span className="skel inl" style={{ width: '10ch' }} />} <Link to={`/securities/${id}`}>{t(VERSION_HISTORY.backToSecurity)}</Link>
                </>
            }
        >
            {versions === 'failed' ? (
                <Note>{t(VERSION_HISTORY.didNotLoad)}</Note>
            ) : (
                <div className="scroll">
                    <table role="table" className="blocks fixed" style={blockLabels([t(TEXT.versionLabel), t(TEXT.createdBy), t(TEXT.createdAt), t(TEXT.sentToCalculation)], '44rem')}>
                        <colgroup>
                            <col style={{ width: '14%' }} />
                            <col style={{ width: '18%' }} />
                            <col style={{ width: '30%' }} />
                            <col />
                        </colgroup>
                        <thead role="rowgroup">
                            <tr role="row">
                                <th role="columnheader">{t(TEXT.versionLabel)}</th>
                                <th role="columnheader">{t(TEXT.createdBy)}</th>
                                <th role="columnheader">{t(TEXT.createdAt)}</th>
                                <th role="columnheader">{t(TEXT.sentToCalculation)}</th>
                            </tr>
                        </thead>
                        <tbody role="rowgroup" aria-busy={waiting || undefined}>
                            {waiting || versions === null
                                ? [0, 1, 2].map((k) => (
                                      <tr role="row" key={k}>
                                          {['70%', '60%', '80%', '70%'].map((width, c) => (
                                              <td role="cell" key={c} className={c > 1 ? 'when' : undefined}>
                                                  <span className="skel" style={{ width }} />
                                              </td>
                                          ))}
                                      </tr>
                                  ))
                                : versions.map((v) => (
                                      <tr
                                          role="row"
                                          key={v.version}
                                          className={`link${open === v.version ? ' open' : ''}`}
                                          onClick={(event) => {
                                              if (event.ctrlKey || event.metaKey || event.shiftKey || event.button) return;
                                              if ((event.target as HTMLElement).closest('a')) return;
                                              navigate(`${path}?version=${v.version}`);
                                          }}
                                      >
                                          <td role="cell">
                                              <Link to={`${path}?version=${v.version}`} aria-current={open === v.version ? 'true' : undefined}>
                                                  {t(TEXT.versionLabel)} {v.version}
                                              </Link>
                                          </td>
                                          <td role="cell">{v.createdBy}</td>
                                          <td role="cell" className="when num">{when(v.createdAt)}</td>
                                          <td role="cell" className="when num">{v.publishedAt ? when(v.publishedAt) : t(TEXT.notYet)}</td>
                                      </tr>
                                  ))}
                        </tbody>
                    </table>
                </div>
            )}
            {open !== null && <VersionView key={open} id={id} version={open} hold={waiting} />}
        </Layout>
    );
}

type Compared = { snapshot: SecuritySnapshot; before: SecuritySnapshot | null };

function VersionView({ id, version, hold }: { id: string; version: number; hold: boolean }) {
    const { t, language } = usePreferences();
    const messages = useMessages();
    const [shown, setShown] = useState<Compared | null | 'missing' | 'failed'>(null);

    useEffect(() => {
        let current = true;
        (async () => {
            try {
                // Both versions must load: a version shown without the one before it would mark no value as changed.
                const [answer, before] = await Promise.all([
                    call(() => registryServiceApi.getSecurityVersion(id, version)),
                    version > 1 ? call(() => registryServiceApi.getSecurityVersion(id, version - 1)) : null,
                ]);
                if (current) setShown({ snapshot: answer.snapshot, before: before?.snapshot ?? null });
            } catch (failure) {
                if (!current) return;
                const why = failure as CallFailure;
                if (why.kind === 'problem' && why.problem.status === 404) return setShown('missing');
                setShown('failed');
                messages.show({ level: 'error', text: (lang) => readFailureText(VERSION_HISTORY.versionNotLoaded, why, RELOAD, lang) });
            }
        })();
        return () => {
            current = false;
        };
    }, [id, version, messages]);

    if (shown === 'missing' && !hold) {
        return (
            <section className="sec">
                <Note>{t(noVersionText(version))}</Note>
            </section>
        );
    }
    if (!shown || shown === 'missing' || shown === 'failed' || hold) {
        const failed = shown === 'failed' && !hold;
        return (
            <section className="sec" aria-busy={failed ? undefined : 'true'}>
                <h2>
                    {t(TEXT.versionLabel)} {version}
                </h2>
                {failed ? <Note>{t(VERSION_HISTORY.versionDidNotLoad)}</Note> : <span className="skel inl" style={{ width: '24ch' }} />}
            </section>
        );
    }

    const { snapshot: d, before: q } = shown;
    const show = {
        text: (x: string | null) => x ?? '',
        date: (x: string | null) => (x ? formatDate(x, language) : ''),
        decimal: (x: string | null) => (x ? formatDecimal(x, language) : ''),
        rate: (x: string | null) => (x ? `${formatPercent(x, language)} ${t(TEXT.perYear)}` : ''),
        percent: (x: string | null) => (x ? formatPercent(x, language) : ''),
        base: (x: string | null) => (x ? t(AMORTIZATION_BASE[x]) : ''),
    };
    type Key = 'code' | 'name' | 'modalityCode' | 'issueDate' | 'compoundingStartDate' | 'maturityDate' | 'adjustmentStartDate' | 'faceValueAtIssue' | 'contractualRate' | 'indexCode' | 'indexPercentage' | 'amortizationBase';
    const was = (key: Key, format: (x: string | null) => string, lang: Language) => {
        if (!q || q[key] === d[key]) return undefined;
        const old = q[key] ? format(q[key]) : pick(lang, VERSION_HISTORY.empty);
        return pick(lang, wasText(old, q.version));
    };
    const row = (label: Pair, key: Key, format: (x: string | null) => string, className?: string, tip?: TipKey): ReadOnlyItem => ({
        label: t(label),
        tip,
        value: <span className={className}>{format(d[key])}</span>,
        was: was(key, format, language),
    });
    // A note stands for a value that the version does not have, so it shows what the version before had in that place.
    const note = (text: Pair, label: Pair, before?: string): ReadOnlyItem => ({ label: t(label), note: true, value: t(text), was: before });
    const wasIndex = q?.indexCode ? pick(language, wasIndexText(q.indexCode, show.percent(q.indexPercentage), q.version)) : undefined;
    const amortizes = d.events.some((e) => e.eventType === 'AMORTIZATION');
    const eventsDiffer = q && JSON.stringify(q.events) !== JSON.stringify(d.events);

    return (
        <section className="sec">
            <h2>
                {t(TEXT.versionLabel)} {d.version}
            </h2>
            <h3 className="vsec">{t(SECTION.identification)}</h3>
            <ReadOnlyGrid items={[row(LABEL.code, 'code', show.text, 'mono'), row(LABEL.name, 'name', show.text), row(LABEL.modality, 'modalityCode', show.text, 'mono', 'modality')]} />
            <ModalityRulesView rules={d} />
            <h3 className="vsec">{t(SECTION.dates)}</h3>
            <ReadOnlyGrid
                items={[
                    row(LABEL.issue, 'issueDate', show.date, 'num', 'issue'),
                    row(LABEL.start, 'compoundingStartDate', show.date, 'num', 'compstart'),
                    row(LABEL.maturity, 'maturityDate', show.date, 'num', 'maturity'),
                    d.adjustmentStartDate ? row(LABEL.adjustment, 'adjustmentStartDate', show.date, 'num', 'adjstart') : note(SECURITY_NOTES.adjustment(d.modalityCode), LABEL.adjustment, was('adjustmentStartDate', show.date, language)),
                ]}
            />
            <h3 className="vsec">{t(SECTION.remuneration)}</h3>
            <ReadOnlyGrid
                items={[
                    row(LABEL.faceValue, 'faceValueAtIssue', show.decimal, 'num', 'vne'),
                    d.contractualRate ? row(LABEL.rate, 'contractualRate', show.rate, 'num', 'contract') : note(SECURITY_NOTES.rate(d.modalityCode), TEXT.contractualRate, was('contractualRate', show.rate, language)),
                    ...(d.indexCode
                        ? [row(LABEL.index, 'indexCode', show.text, 'mono', 'index'), row(LABEL.percentage, 'indexPercentage', show.percent, 'num', 'idxpct')]
                        : [note(SECURITY_NOTES.index(d.modalityCode), LABEL.index, wasIndex)]),
                ]}
            />
            <h3 className="vsec">
                {t(SECTION.events)}
                <TipButton tip="events" name={t(SECTION.events)} />
            </h3>
            {d.events.length ? (
                <div className="scroll">
                    <table role="table" className="blocks" style={blockLabels([t(LABEL.eventDate), t(LABEL.eventType), t(LABEL.fraction)])}>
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
                                    <th role="columnheader" className="r">
                                        {t(LABEL.fraction)}
                                        <TipButton tip="amortfrac" name={t(SECURITY.amortizationFraction)} />
                                    </th>
                                )}
                            </tr>
                        </thead>
                        <tbody role="rowgroup">
                            {d.events.map((e) => (
                                <tr role="row" key={`${e.eventDate}-${e.eventType}`}>
                                    <td role="cell" className="num">{formatDate(e.eventDate, language)}</td>
                                    <td role="cell">{t(EVENT_TYPE[e.eventType])}</td>
                                    {amortizes && <td role="cell" className="r num">{e.amortizationFraction ? formatPercent(e.amortizationFraction, language) : ''}</td>}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            ) : (
                <Note>{t(VERSION_HISTORY.noEvents)}</Note>
            )}
            {amortizes && d.events.some((e) => e.eventType !== 'AMORTIZATION') && <p className="note event-note">{t(SECURITY.onlyAmortization)}</p>}
            {eventsDiffer && q && <p className="note event-note">{t(eventsDifferText(q.version))}</p>}
            {d.amortizationBase && (
                <div className="rules-gap">
                    <ReadOnlyGrid items={[row(LABEL.base, 'amortizationBase', show.base, undefined, 'amortbase')]} />
                </div>
            )}
        </section>
    );
}
