import type { Pair } from './language';

export const TEXT = {
    product: ['finmathly', 'finmathly'],
    skipToContent: ['Skip to content', 'Pular para o conteúdo'],
    menu: ['Menu', 'Menu'],
    language: ['Language', 'Idioma'],
    theme: ['Theme', 'Tema'],
    light: ['Light', 'Claro'],
    dark: ['Dark', 'Escuro'],
    priceCalculation: ['Price calculation', 'Cálculo de preços'],
    securities: ['Securities', 'Títulos'],
    modalities: ['Modalities', 'Modalidades'],
    indexes: ['Indexes', 'Indexadores'],
    main: ['Main', 'Principal'],
    signIn: ['Sign in', 'Entrar'],
    signOut: ['Sign out', 'Sair'],
    signingIn: ['Signing in', 'Entrando'],
    stillSigningIn: ['Still signing in', 'Ainda entrando'],
    signingOut: ['Signing out', 'Saindo'],
    stillSigningOut: ['Still signing out', 'Ainda saindo'],
    signedOut: [
        'Signed out. The next person on this computer must type the credentials to sign in.',
        'Você saiu. A próxima pessoa neste computador precisa digitar as credenciais para entrar.',
    ],
    signInRefused: [
        'Not signed in, because the identity provider refused the sign-in. Please sign in again.',
        'Você não entrou, porque o provedor de identidade recusou o acesso. Entre de novo.',
    ],
    signInUnreachable: [
        'Not signed in, because the identity provider did not answer. Please sign in again.',
        'Você não entrou, porque o provedor de identidade não respondeu. Entre de novo.',
    ],
    signOutFailed: [
        'Not signed out, because the identity provider did not answer. Please try again.',
        'Você não saiu, porque o provedor de identidade não respondeu. Tente de novo.',
    ],
    releasedUnder: ['Released under the Apache License 2.0', 'Publicado sob a Licença Apache 2.0'],
    sourceCode: ['Source code on GitHub', 'Código-fonte no GitHub'],
    about: ['About ', 'Sobre '],
    closeMessage: ['Close message', 'Fechar mensagem'],
    error: ['Error', 'Erro'],
    noOptionMatches: ['No option matches.', 'Nenhuma opção corresponde.'],

    notFound: ['Not found', 'Não encontrado'],
    notFoundText: ['This address leads to no screen. Please go on from the ', 'Este endereço não leva a nenhuma tela. Continue pela '],
    home: ['home', 'tela inicial'],

    selectSecurity: ['Select a security', 'Selecionar um título'],
    newSecurityNote: ['A newly saved security appears in this list once it reaches the calculation service.', 'Um título recém-salvo aparece nesta lista quando chega ao serviço de cálculo.'],
    noSecurityYet: ['No security has reached the calculation service yet.', 'Nenhum título chegou ao serviço de cálculo ainda.'],
    modality: ['Modality', 'Modalidade'],
    maturityDate: ['Maturity date', 'Data de vencimento'],
    contractualRate: ['Contractual rate', 'Taxa do contrato'],
    none: ['None', 'Nenhuma'],
    index: ['Index', 'Indexador'],
    marketRateDayCount: ['Day count convention of the market rate', 'Convenção de contagem de dias da taxa de mercado'],
    inputLimit: ['Input limit', 'Limite de entrada'],
    anyNumber: ['Any number', 'Qualquer número'],
    intermediateCutRule: ['Intermediate cut rule', 'Regra de corte intermediária'],
    outputCutRule: ['Output cut rule', 'Regra de corte de saída'],
    calculationDate: ['Calculation date', 'Data do cálculo'],
    marketRateInput: ['Market rate (% p.a.)', 'Taxa de mercado (% a.a.)'],
    marketRate: ['Market rate', 'Taxa de mercado'],
    perYear: ['p.a.', 'a.a.'],
    pricesNotCalculated: ['Prices not calculated', 'Preços não calculados'],
    securitiesNotLoaded: ['Securities not loaded', 'Títulos não carregados'],
    indexNoUnitPrice: [
        'This security has an index, so it has no unit price (PU) here: the unit price (PU) of a security with an index is out of the scope of finmathly.',
        'Este título tem indexador, então não tem preço unitário (PU) aqui: o preço unitário (PU) de um título com indexador está fora do escopo do finmathly.',
    ],
    noContractualRateNoPar: [
        'This security has no contractual rate, so it has no par unit price (PU par).',
        'Este título não tem taxa do contrato, então não tem PU ao par.',
    ],
    resultPlace: ['Select a security, and its prices will appear here.', 'Selecione um título e os preços dele aparecerão aqui.'],
    pricesHere: ['The prices of the security will appear here.', 'Os preços do título aparecerão aqui.'],
    calculationDateLower: ['calculation date', 'data do cálculo'],
    marketRateLower: ['market rate', 'taxa de mercado'],

    security: ['Security', 'Título'],
    version: ['version', 'versão'],
    unitPrice: ['Unit price (PU)', 'Preço unitário (PU)'],
    parUnitPrice: ['Par unit price (PU par)', 'PU ao par'],
    paymentSchedule: ['Payment schedule', 'Fluxo de pagamentos'],
    paymentDate: ['Payment date', 'Data do pagamento'],
    businessDays: ['Business days', 'Dias úteis'],
    calendarDays: ['Calendar days', 'Dias corridos'],
    payment: ['Payment', 'Pagamento'],
    presentValue: ['Present value', 'Capital'],
    parComponents: ['Components of the par unit price (PU par)', 'Componentes do PU ao par'],

    identification: ['Identification', 'Identificação'],
    category: ['Category', 'Classe'],
    adjustmentStartDate: ['Adjustment start date', 'Data de início da atualização monetária'],
    contractualRateLower: ['contractual rate', 'taxa do contrato'],
    noModalityYet: ['No modality is registered yet.', 'Nenhuma modalidade está cadastrada ainda.'],
    noIndexYet: ['No index is registered yet.', 'Nenhum indexador está cadastrado ainda.'],
    modalityNotLoaded: ['Modality not loaded', 'Modalidade não carregada'],
    keepModality: ['Keep modality', 'Manter modalidade'],
    saving: ['Saving', 'Salvando'],
    stillSaving: ['Still saving', 'Ainda salvando'],
    deleting: ['Deleting', 'Excluindo'],
    stillDeleting: ['Still deleting', 'Ainda excluindo'],
    versionLabel: ['Version', 'Versão'],
    createdBy: ['Created by', 'Criada por'],
    createdAt: ['Created at', 'Criada em'],
    sentToCalculation: ['Sent to the calculation service', 'Enviada ao serviço de cálculo'],
    notYet: ['Not yet', 'Ainda não'],
} satisfies Record<string, Pair>;

const lost = (english: string, portuguese: string): Pair => [
    `${english} not found. It may have been deleted, or its address may be wrong. Please look for it in the `,
    portuguese,
];

export const NOT_FOUND = {
    security: ['Security not found. Its address may be wrong. Please look for it in the ', 'Título não encontrado. O endereço pode estar errado. Procure-o na '],
    modality: lost('Modality', 'Modalidade não encontrada. Pode ter sido excluída, ou o endereço pode estar errado. Procure-a na '),
    index: lost('Index', 'Indexador não encontrado. Pode ter sido excluído, ou o endereço pode estar errado. Procure-o na '),
    securities: ['list of securities', 'lista de títulos'],
    modalities: ['list of modalities', 'lista de modalidades'],
    indexes: ['list of indexes', 'lista de indexadores'],
} satisfies Record<string, Pair>;

export const DAY_COUNT: Record<string, Pair> = {
    BUSINESS_252: ['Business days over 252', 'Dias úteis sobre 252'],
    ACTUAL_365: ['Calendar days over 365', 'Dias corridos sobre 365'],
    ACTUAL_360: ['Calendar days over 360', 'Dias corridos sobre 360'],
    BUSINESS_SEMIANNUAL: ['Business days over 2 times the semiannual interest period', 'Dias úteis sobre 2 vezes o período de juros semestral'],
};

export const CUT_RULE: Record<string, Pair> = {
    ROUND: ['Rounding', 'Arredondamento'],
    TRUNCATE: ['Truncation', 'Truncamento'],
    NONE: ['None, uncut', 'Nenhuma, sem corte'],
};

export const READING: Record<string, Pair> = {
    DISCOUNT: ['at a discount', 'com deságio'],
    PREMIUM: ['at a premium', 'com ágio'],
    AT_PAR: ['at par', 'ao par'],
};

export const CATEGORY: Record<string, Pair> = {
    FIXED_RATE: ['Fixed-rate', 'Prefixado'],
    FLOATING_RATE: ['Floating-rate', 'Pós-fixado'],
    HYBRID: ['Hybrid', 'Híbrido'],
};

export const VALUE_TYPE: Record<string, Pair> = {
    MONTHLY_INDEX_NUMBER: ['Monthly index number', 'Número-índice mensal'],
    DAILY_RATE: ['Daily rate', 'Taxa diária'],
};

export const INDEX_APPLICATION: Record<string, Pair> = {
    OUTSTANDING_FACE_VALUE: ['Outstanding face value (VNe)', 'Saldo do valor nominal (VNe)'],
    RATE_FACTOR: ['Rate factor', 'Fator da taxa'],
};

export const EVENT_TYPE: Record<string, Pair> = {
    INTEREST_PAYMENT: ['Interest payment', 'Pagamento de juros'],
    AMORTIZATION: ['Amortization', 'Amortização'],
    INTEREST_CAPITALIZATION: ['Interest capitalization', 'Incorporação de juros'],
};

export const AMORTIZATION_BASE: Record<string, Pair> = {
    FACE_VALUE_AT_ISSUE: ['Face value at issue (VNE)', 'Valor nominal de emissão (VNE)'],
    OUTSTANDING_FACE_VALUE: ['Outstanding face value (VNe)', 'Saldo do valor nominal (VNe)'],
};

export const COLUMNS = {
    code: ['Code', 'Código'],
    name: ['Name', 'Nome'],
    lastUpdated: ['Last updated', 'Última atualização'],
} satisfies Record<string, Pair>;
