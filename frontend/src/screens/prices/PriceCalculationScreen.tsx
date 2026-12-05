import { useEffect, useMemo, useRef, useState, type ReactNode } from 'react';
import { useSearchParams } from 'react-router-dom';

import { calculationServiceApi } from '../../api';
import { call } from '../../api/call';
import type { CalculableSecurity, CallFailure, PriceResult } from '../../api/types';
import { ComboBox } from '../../components/ComboBox';
import { Field } from '../../components/Field';
import { Layout } from '../../components/Layout';
import { useMessages } from '../../components/Messages';
import { Note } from '../../components/Note';
import { ReadOnly, type ReadOnlyItem } from '../../components/ReadOnly';
import { formatDate, formatDecimal, formatMonth, formatPercent, movePoint, parseIsoDate, untouchedRate } from '../../format/format';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { DAY_COUNT, TEXT } from '../../text/common';
import { CALCULATE_AGAIN, failureText, RELOAD_PAGE } from '../../text/failures';
import { pick, type Language, type Pair } from '../../text/language';
import { indexNoValuesYet, lastPublishedValue, PRICE, typeToSeePrices } from '../../text/prices';
import { cutRuleText, inputLimitText } from '../../text/rules';
import { ResultPanel } from './ResultPanel';
import { checkDate, checkRate, type Checked } from './validation';
import { Skeleton } from '../../components/Skeleton';
import { DELAY_TYPING } from '../../timing';
import sample from '../entry/sample.json';

function lastValueNote(security: CalculableSecurity, language: Language): string | undefined {
    const index = security.index;
    if (!index) return undefined;
    if (!index.latestReferenceDate) return pick(language, indexNoValuesYet(index.code));
    const last = index.valueType === 'MONTHLY_INDEX_NUMBER' ? formatMonth(index.latestReferenceDate, language) : formatDate(index.latestReferenceDate, language);
    return pick(language, lastPublishedValue(index.code, last));
}

function Conventions({ security }: { security: CalculableSecurity }) {
    const { language, t } = usePreferences();
    const rules = security.modality;
    const items: ReadOnlyItem[] = [
        { label: t(TEXT.modality), tip: 'modality' as const, value: <span className="mono">{rules.code}</span> },
        { label: t(TEXT.maturityDate), tip: 'maturity' as const, value: <span className="num">{formatDate(security.maturityDate, language)}</span> },
        {
            label: t(TEXT.contractualRate),
            tip: 'contract' as const,
            value: security.contractualRate ? (
                <>
                    <span className="num">{`${formatPercent(security.contractualRate, language)} ${t(TEXT.perYear)}`}</span>
                    {rules.contractualRateDayCountConvention && `, ${t(DAY_COUNT[rules.contractualRateDayCountConvention]).toLowerCase()}`}
                </>
            ) : (
                t(TEXT.none)
            ),
        },
    ];
    if (security.index && security.indexPercentage) {
        items.push({
            label: t(TEXT.index),
            tip: 'index',
            value: (
                <>
                    <span className="mono">{security.index.code}</span>, {formatPercent(security.indexPercentage, language)}
                </>
            ),
        });
    }
    if (rules.marketRateDayCountConvention) {
        items.push({ label: t(TEXT.marketRateDayCount), tip: 'daycount', value: <>{t(DAY_COUNT[rules.marketRateDayCountConvention])}</> });
    }
    items.push(
        { label: t(TEXT.inputLimit), tip: 'input', value: <>{inputLimitText(rules.inputDecimalPlaces, language)}</> },
        { label: t(TEXT.intermediateCutRule), tip: 'inter', value: <>{cutRuleText(rules.intermediateCutRule, rules.intermediateDecimalPlaces, language)}</> },
        { label: t(TEXT.outputCutRule), tip: 'output', value: <>{cutRuleText(rules.outputCutRule, rules.outputDecimalPlaces, language)}</> },
    );
    return <ReadOnly className="ro conv" items={items} />;
}

function SecuritySkeleton() {
    const { t } = usePreferences();
    const bar = (width: string) => <span className="skel" style={{ width }} />;
    const field = (label: ReactNode, reference = false) => (
        <div className="field">
            <div className="lblrow">
                <span className="lbl">{label}</span>
            </div>
            <span className="skel skbox" />
            {reference && <div className="ref">{bar('30%')}</div>}
        </div>
    );
    return (
        <div aria-hidden="true">
            <dl className="ro conv">
                {[TEXT.modality, TEXT.maturityDate, TEXT.contractualRate, null, TEXT.inputLimit, TEXT.intermediateCutRule, TEXT.outputCutRule].map((label, k) => (
                    <div key={k}>
                        <dt>{label ? t(label) : bar('40%')}</dt>
                        <dd>{bar('60%')}</dd>
                    </div>
                ))}
            </dl>
            <div className="calc-form">
                {field(t(TEXT.calculationDate))}
                {field(bar('40%'), true)}
            </div>
        </div>
    );
}

export function PriceCalculationScreen() {
    const { language, t } = usePreferences();
    const { can } = useSession();
    const messages = useMessages();
    const [params, setParams] = useSearchParams();
    const [securities, setSecurities] = useState<CalculableSecurity[] | 'loading' | 'failed'>('loading');

    const securityId = params.get('security') ?? '';
    const security = Array.isArray(securities) ? securities.find((s) => s.id === securityId) : undefined;
    const fixedRate = security?.modality.category === 'FIXED_RATE';

    const [dateText, setDateText] = useState('');
    const [rateText, setRateText] = useState('');
    const [addressRate, setAddressRate] = useState('');
    const [busy, setBusy] = useState(false);
    const [result, setResult] = useState<PriceResult | null>(null);
    const [announcement, setAnnouncement] = useState('');
    const [now, setNow] = useState(0);
    const typing = useRef(false);
    const asked = useRef('');

    useEffect(() => {
        let current = true;
        call(() => calculationServiceApi.listCalculableSecurities()).then(
            (list) => current && setSecurities(list),
            (failure: CallFailure) => {
                if (!current) return;
                setSecurities('failed');
                messages.show({ level: 'error', text: (lang) => failureText(TEXT.securitiesNotLoaded, failure, RELOAD_PAGE, lang) });
            },
        );
        return () => {
            current = false;
        };
    }, [messages]);

    const filledFor = useRef('');
    useEffect(() => {
        if (!security || filledFor.current === security.id) return;
        filledFor.current = security.id;
        const date = parseIsoDate(params.get('date') ?? '');
        const rate = params.get('marketRate');
        setDateText('value' in date ? formatDate(date.value, language) : '');
        const kept = rate && /^-?\d+(\.\d+)?$/.test(rate) ? rate : '';
        setAddressRate(kept);
        setRateText(kept ? formatDecimal(movePoint(kept, 2), language) : '');
        typing.current = false;
    }, [security, params, language]);

    const previousLanguage = useRef(language);
    const typed = useRef({ dateText, rateText });
    typed.current = { dateText, rateText };
    useEffect(() => {
        const before = previousLanguage.current;
        previousLanguage.current = language;
        if (before === language) return;
        const { dateText, rateText } = typed.current;
        const date = checkDate(dateText, before);
        if (date.value) setDateText(formatDate(date.value, language));
        const rate = checkRate(rateText, before, null);
        if (rate.value) setRateText(formatDecimal(movePoint(rate.value, 2), language));
    }, [language]);

    const options = useMemo(
        () => (Array.isArray(securities) ? securities.map((s) => ({ value: s.id, label: s.code, detail: s.name })) : []),
        [securities],
    );

    const choose = (id: string) => {
        setResult(null);
        setBusy(false);
        asked.current = '';
        filledFor.current = '';
        setParams({ security: id }, { replace: true });
    };

    const places = security?.modality.inputDecimalPlaces ?? null;
    const date = checkDate(dateText, language);
    const rate: Checked = fixedRate ? checkRate(rateText, language, places) : { value: null };
    const marketRate = rate.value ? (untouchedRate(rateText, addressRate, language) ?? rate.value) : rate.value;
    const missing: Pair[] = [];
    if (date.error) missing.push(TEXT.calculationDateLower);
    if (rate.error) missing.push(TEXT.marketRateLower);
    const ready = !!security && !missing.length && !!date.value;
    const request = ready ? [security.id, date.value, marketRate ?? ''].join('|') : '';

    const latest = useRef({ security, date: date.value, rate: marketRate, t, language, messages, setParams });
    latest.current = { security, date: date.value, rate: marketRate, t, language, messages, setParams };
    useEffect(() => {
        if (!request || request === asked.current) return;
        const wait = setTimeout(
            async () => {
                const { security, date, rate, t, language, messages, setParams } = latest.current;
                if (!security || !date) return;
                asked.current = request;
                messages.clear();
                setBusy(true);
                try {
                    const answer = await call(() => calculationServiceApi.calculatePrices(security.id, date, rate ?? null));
                    if (asked.current !== request) return;
                    setResult(answer);
                    const next: Record<string, string> = { security: security.id, date: answer.calculationDate };
                    if (answer.marketRate) next.marketRate = answer.marketRate;
                    setParams(next, { replace: true });
                    const key = answer.unitPrice ? `${t(TEXT.unitPrice)} ${formatDecimal(answer.unitPrice, language)}` : `${t(TEXT.parUnitPrice)} ${formatDecimal(answer.parUnitPrice ?? '', language)}`;
                    setAnnouncement(key);
                } catch (failure) {
                    if (asked.current !== request) return;
                    messages.show({ level: 'error', text: (lang) => failureText(TEXT.pricesNotCalculated, failure as CallFailure, CALCULATE_AGAIN, lang, security) });
                } finally {
                    if (asked.current === request) setBusy(false);
                }
            },
            typing.current ? DELAY_TYPING : 0,
        );
        return () => clearTimeout(wait);
    }, [request, now]);

    const commit = () => {
        typing.current = false;
        setNow((before) => before + 1);
    };
    const type = (set: (text: string) => void) => (text: string) => {
        typing.current = true;
        set(text);
    };
    const shown = result && result.securityId === security?.id ? result : null;
    const waitingNote: Pair = !security ? TEXT.resultPlace : typeToSeePrices(missing);

    return (
        <Layout title={TEXT.priceCalculation} path={[TEXT.priceCalculation]}>
            <div className="pc-grid">
                <div className="pc-left">
                    <ComboBox
                        id="pc-security"
                        label={t(TEXT.selectSecurity)}
                        options={options}
                        loading={securities === 'loading'}
                        value={security ? security.id : ''}
                        onChange={choose}
                        emptyNote={t(securities === 'failed' ? PRICE.securitiesDidNotLoad : TEXT.noSecurityYet)}
                    >
                        <Note>{t(TEXT.newSecurityNote)}</Note>
                    </ComboBox>
                    {securityId && securities === 'loading' && <SecuritySkeleton />}
                    {security && (
                        <>
                            <Conventions security={security} />
                            <form
                                className="calc-form"
                                noValidate
                                onSubmit={(event) => {
                                    event.preventDefault();
                                    if (!busy) asked.current = '';
                                    commit();
                                }}
                            >
                                <Field
                                    key={`date-${security.id}`}
                                    id="pc-date"
                                    kind="text"
                                    label={t(TEXT.calculationDate)}
                                    tip="date"
                                    text={dateText}
                                    onText={type(setDateText)}
                                    onLeave={commit}
                                    check={(text) => checkDate(text, language).error}
                                    note={lastValueNote(security, language)}
                                />
                                {fixedRate ? (
                                    <Field
                                        key={`rate-${security.id}`}
                                        id="pc-rate"
                                        kind="text"
                                        label={t(TEXT.marketRateInput)}
                                        tip="rate"
                                        text={rateText}
                                        onText={type(setRateText)}
                                        onLeave={commit}
                                        check={(text) => checkRate(text, language, places).error}
                                        reference={checkRate(rateText, language, null).value ?? ''}
                                    />
                                ) : (
                                    <Note>{t(TEXT.indexNoUnitPrice)}</Note>
                                )}
                                <button type="submit" hidden />
                            </form>
                        </>
                    )}
                </div>
                <div className="pc-result">
                    {shown ? (
                        busy ? (
                            <Skeleton>
                                <ResultPanel result={shown} pending versionLink={can('registry:read')} />
                            </Skeleton>
                        ) : (
                            <ResultPanel result={shown} versionLink={can('registry:read')} />
                        )
                    ) : busy ? (
                        <Skeleton>
                            <ResultPanel result={sample as PriceResult} pending blank />
                        </Skeleton>
                    ) : (
                        <div className="result-empty">
                            <Note>{t(ready ? TEXT.pricesHere : waitingNote)}</Note>
                        </div>
                    )}
                </div>
            </div>
            <div className="sr" aria-live="polite">
                {announcement}
            </div>
        </Layout>
    );
}
