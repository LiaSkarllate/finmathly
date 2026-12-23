import { compareDecimals, movePoint, parseDate, parseMonth, parseNumber, withoutLeadingZeros } from '../format/format';
import { pick, type Language, type Pair } from './language';
import { placesText } from './rules';

export type InputKind = 'date' | 'month' | 'number' | 'rate';

export type Checked = { value: string; error?: undefined } | { value?: undefined; error: string } | { value: ''; error?: undefined };

export type Range = { above: string; below?: string; error: Pair };

export const inRange = (value: string, { above, below }: Range) => compareDecimals(value, above) > 0 && (below === undefined || compareDecimals(value, below) < 0);

export const INPUT = {
    dateFormat: ['Type the date as month/day/year, such as 11/30/2026.', 'Digite a data como dia/mês/ano, como 30/11/2026.'],
    monthFormat: ['Type the month as month/year, such as 10/2026.', 'Digite o mês como mês/ano, como 10/2026.'],
    noThousands: ['Type the number with no thousands separator, and with “.” for decimals.', 'Digite o número sem separador de milhar, e com “,” para decimais.'],
    code: ['Type a code of up to 30 letters from A to Z, digits and single hyphens between them, such as NTN-B-150531.', 'Digite um código de até 30 letras de A a Z, dígitos e hífens simples entre eles, como NTN-B-150531.'],
    nameLength: ['Type a name of up to 200 characters.', 'Digite um nome de até 200 caracteres.'],
    nameLineBreak: ['Type the name on a single line.', 'Digite o nome em uma única linha.'],
} satisfies Record<string, Pair>;

const BLANKS_AROUND = /^\p{White_Space}+|\p{White_Space}+$/gu;
const CODE = /^[A-Z0-9]+(-[A-Z0-9]+)*$/;
const LINE_BREAK = /[\n\r\u0085\u2028\u2029]/u;

const capitals = (text: string) =>
    Array.from(text, (character) => {
        const capital = character.toUpperCase();
        return capital.length === character.length ? capital : character;
    }).join('');

export const sentCode = (text: string) => capitals(text.replace(BLANKS_AROUND, ''));

/** The most characters that a code has, as set in README 4.6.2. */
export const CODE_LENGTH = 30;

export function checkCode(text: string, required: Pair): Pair | undefined {
    const code = sentCode(text);
    if (!code) return required;
    return code.length <= CODE_LENGTH && CODE.test(code) ? undefined : INPUT.code;
}

export const sentName = (text: string) => text.replace(BLANKS_AROUND, '');

export function checkName(text: string, required: Pair): Pair | undefined {
    const name = sentName(text);
    if (!name) return required;
    if ([...name].length > 200) return INPUT.nameLength;
    return LINE_BREAK.test(name) ? INPUT.nameLineBreak : undefined;
}

export function checkInput(kind: InputKind, text: string, language: Language, required: Pair | null, limit?: number | null, range?: Range): Checked {
    const L = (pair: Pair) => pick(language, pair);
    const ranged = (value: string): Checked => (range && !inRange(value, range) ? { error: L(range.error) } : { value });
    if (kind === 'date' || kind === 'month') {
        const parsed = kind === 'date' ? parseDate(text, language) : parseMonth(text);
        if ('value' in parsed) return { value: parsed.value };
        if ('empty' in parsed) return required ? { error: L(required) } : { value: '' };
        return { error: L(kind === 'date' ? INPUT.dateFormat : INPUT.monthFormat) };
    }
    const parsed = parseNumber(text, language);
    if ('empty' in parsed) return required ? { error: L(required) } : { value: '' };
    if ('thousands' in parsed) return { error: L(INPUT.noThousands) };
    if ('invalid' in parsed) return { error: L(['Type a number, such as 1000.00.', 'Digite um número, como 1000,00.']) };
    const places = (parsed.value.split('.')[1] ?? '').length;
    if (kind === 'rate') {
        if (limit !== undefined && limit !== null && places > limit - 2) return { error: percentPlacesError(limit, language) };
        return ranged(movePoint(parsed.value, -2));
    }
    if (limit !== undefined && limit !== null && places > limit) {
        return { error: L([`Type at most ${placesText(limit, 'en-US')}.`, `Digite no máximo ${placesText(limit, 'pt-BR')}.`]) };
    }
    return ranged(withoutLeadingZeros(parsed.value));
}

const percentPlaces = (limit: number, type: string): Pair =>
    limit - 2 === 0
        ? [`${type} the percentage with no decimal places, which make 2 decimal places as a decimal.`, 'Digite o percentual sem casas decimais, que dão 2 casas decimais como decimal.']
        : [
              `${type} at most ${placesText(limit - 2, 'en-US')} in the percentage, which make ${placesText(limit, 'en-US')} as a decimal.`,
              `Digite no máximo ${placesText(limit - 2, 'pt-BR')} no percentual, que dão ${placesText(limit, 'pt-BR')} como decimal.`,
          ];

export const percentPlacesError = (limit: number, language: Language): string => pick(language, percentPlaces(limit, 'Type'));

export const percentPlacesRequest = (limit: number, language: Language): string => pick(language, percentPlaces(limit, 'Please type'));
