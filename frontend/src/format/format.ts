import type { Language } from '../text/language';

const decimalSeparator = (language: Language) => (language === 'pt-BR' ? ',' : '.');
const pad2 = (n: number) => String(n).padStart(2, '0');

export function movePoint(value: string, places: number): string {
    const negative = value.startsWith('-');
    const [integer, fraction = ''] = (negative ? value.slice(1) : value).split('.');
    let digits = integer + fraction;
    let point = integer.length + places;
    if (point <= 0) {
        digits = '0'.repeat(1 - point) + digits;
        point = 1;
    }
    if (point > digits.length) digits += '0'.repeat(point - digits.length);
    const head = digits.slice(0, point).replace(/^0+(?=\d)/, '');
    const tail = digits.slice(point);
    return (negative ? '-' : '') + head + (tail ? '.' + tail : '');
}

export const withoutLeadingZeros = (value: string) => value.replace(/^(-?)0+(?=\d)/, '$1');

export function compareDecimals(a: string, b: string): number {
    const places = Math.max(...[a, b].map((value) => (value.split('.')[1] ?? '').length));
    const difference = BigInt(movePoint(a, places)) - BigInt(movePoint(b, places));
    return difference > 0n ? 1 : difference < 0n ? -1 : 0;
}

export function formatDecimal(value: string, language: Language): string {
    const negative = value.startsWith('-');
    const plain = negative ? value.slice(1) : value;
    return (negative ? '−' : '') + plain.replace('.', decimalSeparator(language));
}

export const untouchedRate = (text: string, decimal: string | null | undefined, language: Language): string | null =>
    decimal && text === formatDecimal(movePoint(decimal, 2), language) ? decimal : null;

export const formatPercent = (value: string, language: Language) => formatDecimal(movePoint(value, 2), language) + '%';

export function formatDate(iso: string, language: Language): string {
    const [year, month, day] = iso.split('-');
    return language === 'pt-BR' ? `${day}/${month}/${year}` : `${month}/${day}/${year}`;
}

export const formatMonth = (iso: string, language: Language) =>
    new Date(`${iso}T12:00:00`).toLocaleDateString(language, { month: 'long', year: 'numeric' });

export const formatMonthName = (iso: string, language: Language) =>
    new Date(`${iso}T12:00:00`).toLocaleDateString(language, { month: 'long' });

export function formatDateTime(utc: string, language: Language): { date: string; time: string } {
    const moment = new Date(utc);
    const local = `${moment.getFullYear()}-${pad2(moment.getMonth() + 1)}-${pad2(moment.getDate())}`;
    let offset = 'GMT';
    try {
        offset = new Intl.DateTimeFormat('en-US', { timeZoneName: 'shortOffset' }).formatToParts(moment).find((p) => p.type === 'timeZoneName')?.value ?? 'GMT';
    } catch {
    }
    const hours = moment.getHours();
    const minutes = pad2(moment.getMinutes());
    const time = language === 'pt-BR' ? `${pad2(hours)}:${minutes}` : `${hours % 12 || 12}:${minutes} ${hours >= 12 ? 'PM' : 'AM'}`;
    return { date: formatDate(local, language), time: `${time} (${offset})` };
}

export type Parsed = { value: string } | { empty: true } | { invalid: true };

export function parseDate(text: string, language: Language): Parsed {
    const typed = text.trim();
    if (!typed) return { empty: true };
    const match = typed.match(/^(\d{1,2})\/(\d{1,2})\/(\d{4})$/);
    if (!match) return { invalid: true };
    const [, first, second, year] = match;
    const month = Number(language === 'pt-BR' ? second : first);
    const day = Number(language === 'pt-BR' ? first : second);
    const date = new Date(Date.UTC(Number(year), month - 1, day));
    if (date.getUTCMonth() !== month - 1 || date.getUTCDate() !== day) return { invalid: true };
    return { value: `${year}-${pad2(month)}-${pad2(day)}` };
}

export function parseIsoDate(text: string): Parsed {
    const match = text.match(/^(\d{4})-(\d{2})-(\d{2})$/);
    return match ? parseDate(`${match[2]}/${match[3]}/${match[1]}`, 'en-US') : { invalid: true };
}

export function parseNumber(text: string, language: Language): Parsed | { thousands: true } {
    const typed = text.trim().replace(/^[-‐−]/, '-');
    if (!typed) return { empty: true };
    const separator = decimalSeparator(language);
    if (/\s/.test(typed) || typed.includes(separator === ',' ? '.' : ',')) return { thousands: true };
    if (!new RegExp(`^-?\\d+(\\${separator}\\d+)?$`).test(typed)) return { invalid: true };
    return { value: typed.replace(separator, '.') };
}

export function rewriteDate(text: string, from: Language, to: Language): string {
    const parsed = parseDate(text, from);
    return 'value' in parsed ? formatDate(parsed.value, to) : text;
}

export function rewriteNumber(text: string, from: Language, to: Language): string {
    const parsed = parseNumber(text, from);
    return 'value' in parsed ? formatDecimal(parsed.value, to) : text;
}

export const formatMonthNumber = (iso: string) => `${iso.slice(5, 7)}/${iso.slice(0, 4)}`;

export function parseMonth(text: string): Parsed {
    const typed = text.trim();
    if (!typed) return { empty: true };
    const match = typed.match(/^(\d{1,2})\/(\d{4})$/);
    if (!match || Number(match[1]) < 1 || Number(match[1]) > 12) return { invalid: true };
    return { value: `${match[2]}-${pad2(Number(match[1]))}-01` };
}
