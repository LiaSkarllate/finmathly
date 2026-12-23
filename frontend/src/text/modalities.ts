import { COLUMNS, EVENT_TYPE, TEXT } from './common';
import type { Pair } from './language';

export const LABEL = {
    code: COLUMNS.code,
    name: COLUMNS.name,
    category: TEXT.category,
    indexApplication: ['Index factor application', 'Incidência do fator do indexador'],
    contractualDayCount: ['Day count convention of the contractual rate', 'Convenção de contagem de dias da taxa do contrato'],
    marketDayCount: TEXT.marketRateDayCount,
    input: TEXT.inputLimit,
    intermediate: TEXT.intermediateCutRule,
    intermediatePlaces: ['Intermediate decimal places', 'Casas decimais intermediárias'],
    output: TEXT.outputCutRule,
    outputPlaces: ['Output decimal places', 'Casas decimais de saída'],
} satisfies Record<string, Pair>;

export const DAY_COUNT_OF: Record<'contractual' | 'market', Pair> = {
    contractual: ['the day count convention of the contractual rate', 'a convenção de contagem de dias da taxa do contrato'],
    market: ['the day count convention of the market rate', 'a convenção de contagem de dias da taxa de mercado'],
};

export const SECTIONS: Record<string, Pair> = {
    identification: TEXT.identification,
    remuneration: ['Remuneration', 'Remuneração'],
    dayCount: ['Day count conventions', 'Convenções de contagem de dias'],
    limitAndCuts: ['Input limit and cut rules', 'Limite de entrada e regras de corte'],
    events: ['Event types allowed', 'Tipos de evento permitidos'],
};

export const MODALITY = {
    new: ['New modality', 'Nova modalidade'],
    noWrite: ['Your account can read modalities but not change them. Please ask for access to change them.', 'Sua conta pode ler modalidades, mas não alterá-las. Peça acesso para alterá-las.'],
    uncut: ['An uncut value has no number of decimal places.', 'Um valor sem corte não tem número de casas decimais.'],
    didNotLoad: ['The modality did not load.', 'A modalidade não carregou.'],
    backToList: ['Back to modalities', 'Voltar às modalidades'],
    register: ['Register modality', 'Cadastrar modalidade'],
    save: ['Save modality', 'Salvar modalidade'],
    reload: ['Reload modality', 'Recarregar modalidade'],
    openTaken: ['Open that modality', 'Abrir essa modalidade'],
    reloadReplaces: ['The stored modality will replace the values on this screen.', 'A modalidade armazenada vai substituir os valores desta tela.'],
    deleteTitle: ['Delete modality?', 'Excluir modalidade?'],
    delete: ['Delete modality', 'Excluir modalidade'],
    changeCategoryTitle: ['Change category?', 'Trocar classe?'],
    changeCategory: ['Change category', 'Trocar classe'],
    keepCategory: ['Keep category', 'Manter classe'],
    lostIndexApplication: ['the index factor application', 'a incidência do fator do indexador'],
    wholePlaces: ['Type a whole number of decimal places, such as 6.', 'Digite um número inteiro de casas decimais, como 6.'],
    yes: ['Yes', 'Sim'],
    no: ['No', 'Não'],
    eventTypes: ['Event types', 'Tipos de evento'],
    noEventType: ['None', 'Nenhum'],
    categoryFirst: ['Choose the category first: it decides the fields of this section.', 'Escolha a classe primeiro: ela decide os campos desta seção.'],
    hasContractualRate: ['Has a contractual rate', 'Tem taxa do contrato'],
    hybridHasRate: ['A hybrid modality always has a contractual rate.', 'Uma modalidade híbrida sempre tem taxa do contrato.'],
    floatingHasNoRate: ['A floating-rate modality never has a contractual rate.', 'Uma modalidade pós-fixada nunca tem taxa do contrato.'],
    fixedHasNoApplication: ['A fixed-rate modality has no index, so it has no index factor application.', 'Uma modalidade prefixada não tem indexador, então não tem incidência do fator do indexador.'],
    noContractualDayCount: ['Without a contractual rate, there is no day count convention for it.', 'Sem taxa do contrato, não há convenção de contagem de dias para ela.'],
    marketDayCountOnlyFixed: [
        'A unit price (PU) is calculated only for a fixed-rate modality, so only it has a day count convention for the market rate.',
        'O preço unitário (PU) só é calculado para modalidade prefixada, então só ela tem convenção de contagem de dias da taxa de mercado.',
    ],
    inputNote: [
        'Leave it empty for no limit. A limit is at least 2, so that a whole percentage fits, such as 13%, which is 0.13.',
        'Deixe vazio para não ter limite. Um limite é de pelo menos 2, para caber um percentual inteiro, como 13%, que é 0,13.',
    ],
    applicationFirst: [
        'Choose the index factor application first: it decides whether this modality has a source of interest.',
        'Escolha a incidência do fator do indexador primeiro: ela decide se esta modalidade tem fonte de juros.',
    ],
    fixedHasNoRemuneration: [
        'A fixed-rate modality has no index, so, without a contractual rate, it has no source of interest: it allows no interest payment and no interest capitalization. It allows no amortization either: its securities repay the whole face value at issue (VNE) on the maturity date.',
        'Uma modalidade prefixada não tem indexador, então, sem taxa do contrato, não tem fonte de juros: não permite pagamento nem incorporação de juros. Também não permite amortização: seus títulos pagam o valor nominal de emissão (VNE) inteiro na data de vencimento.',
    ],
    floatingHasNoInterest: [
        'Without a contractual rate, and with the index factor on the outstanding face value (VNe), not on the rate factor, this modality has no source of interest: it allows no interest payment and no interest capitalization.',
        'Sem taxa do contrato, e com o fator do indexador sobre o saldo do valor nominal (VNe), e não sobre o fator da taxa, esta modalidade não tem fonte de juros: não permite pagamento nem incorporação de juros.',
    ],
} satisfies Record<string, Pair>;

export const RULE_FIELD: ReadonlyMap<string, Pair> = new Map<string, Pair>([
    ['category', LABEL.category],
    ['indexFactorApplication', LABEL.indexApplication],
    ['hasContractualRate', MODALITY.hasContractualRate],
    ['contractualRateDayCountConvention', LABEL.contractualDayCount],
    ['marketRateDayCountConvention', LABEL.marketDayCount],
    ['inputDecimalPlaces', LABEL.input],
    ['intermediateCutRule', LABEL.intermediate],
    ['intermediateDecimalPlaces', LABEL.intermediatePlaces],
    ['outputCutRule', LABEL.output],
    ['outputDecimalPlaces', LABEL.outputPlaces],
    ['allowsInterestPayment', EVENT_TYPE.INTEREST_PAYMENT],
    ['allowsAmortization', EVENT_TYPE.AMORTIZATION],
    ['allowsInterestCapitalization', EVENT_TYPE.INTEREST_CAPITALIZATION],
]);

export const atMostPlaces = (most: number): Pair => [
    `Type at most ${most}, the number of digits with which every calculation works.`,
    `Digite no máximo ${most}, o número de dígitos com que todo cálculo trabalha.`,
];

export const atLeastPlaces = (least: number): Pair => [
    `Type at least ${least}, so that a whole percentage, such as 13%, which is 0.13 as a decimal, can be typed.`,
    `Digite pelo menos ${least}, para que um percentual inteiro, como 13%, que é 0,13 como decimal, possa ser digitado.`,
];

export const chooseDayCount = (name: Pair): Pair => [`Choose ${name[0]}.`, `Escolha ${name[1]}.`];

export const modalityUnchanged = (code: string): Pair => [`Nothing changed in modality ${code}.`, `Nada mudou na modalidade ${code}.`];

export const modalitySaved = (code: string): Pair => [`Modality ${code} saved.`, `Modalidade ${code} salva.`];

export const deleteModalityBody = (code: string): Pair => [`${code} will be deleted. No security refers to it.`, `${code} será excluída. Nenhum título se refere a ela.`];

export const modalityDeleted = (code: string): Pair => [`Modality ${code} deleted.`, `Modalidade ${code} excluída.`];

export const noModalityCode = (search: string): Pair => [`No modality code starts with “${search}”.`, `Nenhuma modalidade tem código que começa com “${search}”.`];
