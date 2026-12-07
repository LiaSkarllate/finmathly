export type Language = 'en-US' | 'pt-BR';

export type Pair = readonly [english: string, portuguese: string];

export const pick = (language: Language, [english, portuguese]: Pair) => (language === 'pt-BR' ? portuguese : english);
