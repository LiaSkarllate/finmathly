import { Link } from 'react-router-dom';

import type { ParUnitPriceComponents, PriceResult } from '../../api/types';
import { BothWidths } from '../../components/BothWidths';
import { TipButton, WithTip } from '../../components/ConceptTip';
import { Logo } from '../../components/icons';
import { Note } from '../../components/Note';
import { ReadOnly, type ReadOnlyItem } from '../../components/ReadOnly';
import { blockLabels } from '../../components/RecordList';
import { formatDate, formatDateTime, formatDecimal, formatPercent } from '../../format/format';
import { usePreferences } from '../../preferences/Preferences';
import { READING, TEXT } from '../../text/common';
import { pick, type Language, type Pair } from '../../text/language';
import { PAR_COMPONENT, readingAgainstFace, readingAgainstPar, responseRecorded } from '../../text/prices';
import type { TipKey } from '../../text/tips';

type Kind = 'decimal' | 'percent' | 'rate' | 'date' | 'count';

type ComponentKey = keyof ParUnitPriceComponents | 'parUnitPrice';

const COMPONENTS: Record<ComponentKey, { label: Pair; kind: Kind; tip?: TipKey }> = {
    outstandingFaceValue: { label: PAR_COMPONENT.outstandingFaceValue, kind: 'decimal', tip: 'vneo' },
    indexPercentage: { label: PAR_COMPONENT.indexPercentage, kind: 'percent', tip: 'idxpct' },
    adjustmentStartDate: { label: PAR_COMPONENT.adjustmentStartDate, kind: 'date', tip: 'adjstart' },
    adjustmentFactor: { label: PAR_COMPONENT.adjustmentFactor, kind: 'decimal', tip: 'adjfactor' },
    adjustedFaceValue: { label: PAR_COMPONENT.adjustedFaceValue, kind: 'decimal', tip: 'vna' },
    interestPeriodStartDate: { label: PAR_COMPONENT.interestPeriodStartDate, kind: 'date', tip: 'period' },
    businessDaysSincePeriodStart: { label: PAR_COMPONENT.businessDaysSincePeriodStart, kind: 'count', tip: 'bdays' },
    calendarDaysSincePeriodStart: { label: PAR_COMPONENT.calendarDaysSincePeriodStart, kind: 'count', tip: 'cdays' },
    businessDaysInPeriod: { label: PAR_COMPONENT.businessDaysInPeriod, kind: 'count', tip: 'bdays' },
    termInYears: { label: PAR_COMPONENT.termInYears, kind: 'decimal', tip: 'term' },
    contractualRate: { label: PAR_COMPONENT.contractualRate, kind: 'rate', tip: 'contract' },
    rateFactor: { label: PAR_COMPONENT.rateFactor, kind: 'decimal', tip: 'ratefactor' },
    indexFactor: { label: PAR_COMPONENT.indexFactor, kind: 'decimal', tip: 'idxfactor' },
    compoundingFactor: { label: PAR_COMPONENT.compoundingFactor, kind: 'decimal', tip: 'compfactor' },
    keptInterest: { label: PAR_COMPONENT.keptInterest, kind: 'decimal', tip: 'kept' },
    parUnitPrice: { label: PAR_COMPONENT.parUnitPrice, kind: 'decimal' },
};

const ADJUSTED_ORDER: (keyof ParUnitPriceComponents)[] = [
    'outstandingFaceValue', 'indexPercentage', 'adjustmentStartDate', 'adjustmentFactor', 'adjustedFaceValue', 'interestPeriodStartDate',
    'businessDaysSincePeriodStart', 'calendarDaysSincePeriodStart', 'businessDaysInPeriod', 'termInYears', 'contractualRate', 'rateFactor',
    'indexFactor', 'compoundingFactor', 'keptInterest',
];
const RATE_FACTOR_ORDER: (keyof ParUnitPriceComponents)[] = [
    'outstandingFaceValue', 'interestPeriodStartDate', 'businessDaysSincePeriodStart', 'calendarDaysSincePeriodStart', 'businessDaysInPeriod',
    'termInYears', 'contractualRate', 'rateFactor', 'indexPercentage', 'indexFactor', 'compoundingFactor', 'keptInterest',
];

function componentsOf(result: PriceResult): [ComponentKey, string][] {
    const components = result.parUnitPriceComponents;
    if (!components || !result.parUnitPrice) return [];
    const order = result.indexFactorApplication === 'OUTSTANDING_FACE_VALUE' ? ADJUSTED_ORDER : RATE_FACTOR_ORDER;
    const shown: [ComponentKey, string][] = order.filter((key) => components[key] !== null).map((key) => [key, String(components[key])]);
    return [...shown, ['parUnitPrice', result.parUnitPrice]];
}

function valueText(kind: Kind, value: string, language: Language): string {
    if (kind === 'decimal') return formatDecimal(value, language);
    if (kind === 'percent') return formatPercent(value, language);
    if (kind === 'rate') return `${formatPercent(value, language)} ${pick(language, TEXT.perYear)}`;
    if (kind === 'date') return formatDate(value, language);
    return value;
}

function Figure({ label, value, tip, keyFigure }: { label: string; value: string; tip: TipKey; keyFigure: boolean }) {
    return (
        <div>
            <div className="lblrow">
                <WithTip text={label} tip={tip} as="span" />
            </div>
            <div className={`${keyFigure ? 'key' : 'sec-fig'} num`}>{value}</div>
        </div>
    );
}

function readingText(result: PriceResult, language: Language): string {
    if (!result.unitPrice || !result.reading) return '';
    const reading = READING[result.reading];
    const atPar = result.reading === 'AT_PAR';
    return pick(language, result.parUnitPrice ? readingAgainstPar(reading, atPar) : readingAgainstFace(reading, atPar));
}

export function ResultPanel({ result, pending = false, blank = false, versionLink = false }: { result: PriceResult; pending?: boolean; blank?: boolean; versionLink?: boolean }) {
    const { language, t } = usePreferences();
    const decimal = (value: string) => formatDecimal(value, language);
    const recorded = formatDateTime(result.calculatedAt, language);
    const calendar = /^ACTUAL/.test(result.marketRateDayCountConvention ?? '');
    const daysLabel = calendar ? TEXT.calendarDays : TEXT.businessDays;

    const header: ReadOnlyItem[] = [
        {
            label: t(TEXT.security),
            tip: 'security' as const,
            value: (
                <>
                    <span className="mono">{result.securityCode}</span>,{' '}
                    {versionLink ? (
                        <Link to={`/securities/${result.securityId}/versions?version=${result.securityVersion}`}>{`${t(TEXT.version)} ${result.securityVersion}`}</Link>
                    ) : (
                        `${t(TEXT.version)} ${result.securityVersion}`
                    )}
                </>
            ),
        },
        { label: t(TEXT.calculationDate), tip: 'date' as const, value: <span className="num">{formatDate(result.calculationDate, language)}</span> },
    ];
    if (result.unitPrice && result.marketRate) {
        header.push({
            label: t(TEXT.marketRate),
            tip: 'rate',
            value: <span className="num">{`${formatPercent(result.marketRate, language)} ${t(TEXT.perYear)}`}</span>,
        });
    }

    return (
        <div className={`result panel${pending ? ' pending' : ''}${blank ? ' blank' : ''}`} id={pending ? undefined : 'result'}>
            <span className="mark" aria-hidden="true">
                <Logo />
            </span>
            <ReadOnly className="ro rhead" items={header} />
            <div className="figs">
                {result.unitPrice ? (
                    <>
                        <Figure label={t(TEXT.unitPrice)} value={decimal(result.unitPrice)} tip="unit" keyFigure />
                        {result.parUnitPrice ? (
                            <Figure label={t(TEXT.parUnitPrice)} value={decimal(result.parUnitPrice)} tip="par" keyFigure={false} />
                        ) : (
                            <Note>{t(TEXT.noContractualRateNoPar)}</Note>
                        )}
                    </>
                ) : (
                    result.parUnitPrice && <Figure label={t(TEXT.parUnitPrice)} value={decimal(result.parUnitPrice)} tip="par" keyFigure />
                )}
            </div>
            {result.unitPrice && (
                <p className="reading">
                    <span className="txt">{readingText(result, language)}</span>
                </p>
            )}
            <div className="details">
                {result.unitPrice && (
                    <div className="part">
                        <h3>
                            <WithTip text={t(TEXT.paymentSchedule)} tip="howpu" />
                        </h3>
                        <div className="scroll">
                            <table className="blocks sched" role="table" style={blockLabels([t(TEXT.paymentDate), t(daysLabel), t(TEXT.payment), t(TEXT.presentValue)])}>
                                <colgroup>
                                    <col className="date" />
                                    <col className="days" />
                                    <col />
                                    <col />
                                </colgroup>
                                <thead role="rowgroup">
                                    <tr role="row">
                                        <th role="columnheader">
                                            <BothWidths text={TEXT.paymentDate} />
                                        </th>
                                        <th role="columnheader" className="r">
                                            <BothWidths text={daysLabel} />
                                            <TipButton tip={calendar ? 'cdays' : 'bdays'} name={t(daysLabel)} />
                                        </th>
                                        <th role="columnheader" className="r">
                                            <BothWidths text={TEXT.payment} />
                                        </th>
                                        <th role="columnheader" className="r">
                                            <BothWidths text={TEXT.presentValue} />
                                            <TipButton tip="pv" name={t(TEXT.presentValue)} />
                                        </th>
                                    </tr>
                                </thead>
                                <tbody role="rowgroup">
                                    {result.paymentSchedule.map((payment) => (
                                        <tr key={payment.paymentDate} role="row">
                                            <td role="cell" className="num">
                                                {formatDate(payment.paymentDate, language)}
                                            </td>
                                            <td role="cell" className="r num">
                                                {payment.days}
                                            </td>
                                            <td role="cell" className="r num">
                                                {decimal(payment.payment)}
                                            </td>
                                            <td role="cell" className="r num">
                                                {decimal(payment.presentValue)}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                                <tfoot role="rowgroup">
                                    <tr role="row">
                                        <td role="cell" colSpan={3}>
                                            {t(TEXT.unitPrice)}
                                        </td>
                                        <td role="cell" className="r num">
                                            {decimal(result.unitPrice)}
                                        </td>
                                    </tr>
                                </tfoot>
                            </table>
                        </div>
                    </div>
                )}
                {result.parUnitPrice && (
                    <div className="part">
                        <h3>
                            <WithTip text={t(TEXT.parComponents)} tip="howpar" />
                        </h3>
                        <ReadOnly
                            className="ro conv"
                            items={componentsOf(result).map(([key, value], k, all) => {
                                const component = COMPONENTS[key];
                                const shown = valueText(component.kind, value, language);
                                return {
                                    label: t(component.label),
                                    tip: component.tip,
                                    value: <span className={`num${k === all.length - 1 ? ' total-value' : ''}`}>{shown}</span>,
                                };
                            })}
                        />
                    </div>
                )}
            </div>
            <p className="note final">
                <span className="txt">{t(responseRecorded(recorded.date, recorded.time, result.securityVersion, result.securityCode))}</span>
            </p>
        </div>
    );
}
