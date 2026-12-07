import { movePoint, parseDate, parseNumber } from '../../format/format';
import { INPUT, inRange, percentPlacesError } from '../../text/inputs';
import { pick, type Language } from '../../text/language';
import { PRICE } from '../../text/prices';
import { RANGE } from '../ranges';

export type Checked = { value: string; error?: undefined } | { value?: undefined; error: string } | { value: null; error?: undefined };

export function checkDate(text: string, language: Language): Checked {
    const parsed = parseDate(text, language);
    if ('value' in parsed) return { value: parsed.value };
    if ('empty' in parsed) return { error: pick(language, PRICE.noDate) };
    return { error: pick(language, INPUT.dateFormat) };
}

export function checkRate(text: string, language: Language, inputDecimalPlaces: number | null): Checked {
    const parsed = parseNumber(text, language);
    if ('empty' in parsed) return { error: pick(language, PRICE.noRate) };
    if ('thousands' in parsed) return { error: pick(language, INPUT.noThousands) };
    if ('invalid' in parsed) return { error: pick(language, PRICE.rateExample) };
    const percentPlaces = (parsed.value.split('.')[1] ?? '').length;
    if (inputDecimalPlaces !== null && percentPlaces > inputDecimalPlaces - 2) return { error: percentPlacesError(inputDecimalPlaces, language) };
    const value = movePoint(parsed.value, -2);
    if (!inRange(value, RANGE.marketRate)) return { error: pick(language, RANGE.marketRate.error) };
    return { value };
}
