import { CUT_RULE, TEXT } from './common';
import { pick, type Language } from './language';

export const placesText = (places: number, language: Language) =>
    places === 1 ? pick(language, ['1 decimal place', '1 casa decimal']) : `${places} ${pick(language, ['decimal places', 'casas decimais'])}`;

export const inputLimitText = (places: number | null, language: Language) => (places === null ? pick(language, TEXT.anyNumber) : placesText(places, language));

export const cutRuleText = (rule: string, places: number | null, language: Language) =>
    rule === 'NONE' ? pick(language, CUT_RULE.NONE) : `${pick(language, CUT_RULE[rule])}, ${placesText(places ?? 0, language)}`;
