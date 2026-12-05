import { TEXT } from './common';
import type { Pair } from './language';

export const PRICE = {
    securitiesDidNotLoad: ['The securities did not load.', 'Os títulos não carregaram.'],
    noDate: ['Type the calculation date.', 'Digite a data do cálculo.'],
    noRate: ['Type the market rate.', 'Digite a taxa de mercado.'],
    rateExample: ['Type a number, such as 13.5.', 'Digite um número, como 13,5.'],
    rateAtMostMinus100: [
        'Type a rate greater than −100%, since a rate of −100% or less has no unit price (PU).',
        'Digite uma taxa maior que −100%, porque uma taxa de −100% ou menos não tem preço unitário (PU).',
    ],
} satisfies Record<string, Pair>;

export const indexNoValuesYet = (code: string): Pair => [`${code} has no values yet.`, `O ${code} ainda não tem valores.`];

export const lastPublishedValue = (code: string, last: string): Pair => [`The last published ${code} value is for ${last}.`, `O último valor publicado do ${code} é de ${last}.`];

export const typeToSeePrices = (missing: Pair[]): Pair => [
    `Type the ${missing.map((pair) => pair[0]).join(' and the ')}, and the prices will appear here.`,
    `Digite a ${missing.map((pair) => pair[1]).join(' e a ')}${missing.length > 1 ? ',' : ''} e os preços aparecerão aqui.`,
];

export const PAR_COMPONENT = {
    outstandingFaceValue: ['Outstanding face value (VNe)', 'Saldo do valor nominal (VNe)'],
    indexPercentage: ['Index percentage', 'Percentual do indexador'],
    adjustmentStartDate: TEXT.adjustmentStartDate,
    adjustmentFactor: ['Adjustment factor', 'Fator de atualização'],
    adjustedFaceValue: ['Adjusted face value (VNA)', 'Valor nominal atualizado (VNA)'],
    interestPeriodStartDate: ['Start date of the interest period', 'Data de início do período de juros'],
    businessDaysSincePeriodStart: ['Business days since the start of the interest period', 'Dias úteis desde o início do período de juros'],
    calendarDaysSincePeriodStart: ['Calendar days since the start of the interest period', 'Dias corridos desde o início do período de juros'],
    businessDaysInPeriod: ['Business days in the interest period', 'Dias úteis no período de juros'],
    termInYears: ['Term in years', 'Prazo em anos'],
    contractualRate: TEXT.contractualRate,
    rateFactor: ['Rate factor', 'Fator da taxa'],
    indexFactor: ['Index factor', 'Fator do indexador'],
    compoundingFactor: ['Compounding factor', 'Fator de capitalização'],
    keptInterest: ['Kept interest', 'Juros retidos'],
    parUnitPrice: TEXT.parUnitPrice,
} satisfies Record<string, Pair>;

const linking = (atPar: boolean) => (atPar ? 'with' : 'to');

export const readingAgainstPar = (reading: Pair, atPar: boolean): Pair => [`Reading: ${reading[0]} ${linking(atPar)} the par unit price (PU par).`, `Leitura: ${reading[1]} em relação ao PU ao par.`];

export const readingAgainstFace = (reading: Pair, atPar: boolean): Pair => [
    `Reading: ${reading[0]} ${linking(atPar)} the face value at issue (VNE).`,
    `Leitura: ${reading[1]} em relação ao valor nominal de emissão (VNE).`,
];

export const responseRecorded = (date: string, time: string, version: number, code: string): Pair => [
    `Response recorded from the calculation service on ${date} at ${time}, with version ${version} of ${code} and the rules of its modality at that moment. Not an offer or a recommendation.`,
    `Resposta gravada do serviço de cálculo em ${date} às ${time}, com a versão ${version} de ${code} e as regras da sua modalidade naquele momento. Não é oferta nem recomendação.`,
];
