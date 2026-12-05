import { VALUE_RANGE } from '../text/indexes';
import type { Range } from '../text/inputs';
import { PRICE } from '../text/prices';
import { SECURITY_RANGE } from '../text/securities';

export const RANGE = {
    faceValue: { above: '0', error: SECURITY_RANGE.faceValue },
    contractualRate: { above: '-1', error: SECURITY_RANGE.rate },
    indexPercentage: { above: '0', error: SECURITY_RANGE.percentage },
    amortizationFraction: { above: '0', below: '1', error: SECURITY_RANGE.fraction },
    monthlyIndexNumber: { above: '0', error: VALUE_RANGE.monthly },
    dailyRate: { above: '-1', error: VALUE_RANGE.daily },
    marketRate: { above: '-1', error: PRICE.rateAtMostMinus100 },
} satisfies Record<string, Range>;
