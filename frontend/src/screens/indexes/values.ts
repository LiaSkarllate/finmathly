import type { Column } from '../../components/RecordList';
import { formatDate, formatDecimal, formatMonthNumber, formatPercent } from '../../format/format';
import { COLUMNS, TEXT } from '../../text/common';
import { HISTORY, VALUE_LIST } from '../../text/indexes';
import { pick, type Language, type Pair } from '../../text/language';

const withDots = ([english, portuguese]: Pair): Pair => [`${english}...`, `${portuguese}...`];

export const VALUE_COLUMNS = (withHistory: boolean): Column[] => [
    { header: VALUE_LIST.referenceDate, kind: 'date', tip: 'ref' },
    { header: VALUE_LIST.indexValue, kind: 'number', right: true, tip: 'ivalue', samples: [['0000000.000000', '0000000,000000'], VALUE_LIST.rateSample] },
    { header: TEXT.versionLabel, kind: 'number', right: true, samples: [['000', '000']] },
    { header: COLUMNS.lastUpdated, kind: 'when' },
    ...(withHistory ? [{ header: ['', ''] as Pair, kind: 'button' as const, right: true, samples: [HISTORY.show, HISTORY.hide, withDots(HISTORY.loading), withDots(HISTORY.stillLoading)] }] : []),
];

export const referenceShown = (referenceDate: string, monthly: boolean, language: Language) => (monthly ? formatMonthNumber(referenceDate) : formatDate(referenceDate, language));

export const valueShown = (value: string, monthly: boolean, language: Language) =>
    monthly ? formatDecimal(value, language) : `${formatPercent(value, language)} ${pick(language, TEXT.perYear)}`;
