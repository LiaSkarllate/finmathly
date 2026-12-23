import { COLUMNS, TEXT } from './common';
import type { Pair } from './language';

export const SECURITY_NOTES = {
    rate: (code: string): Pair => [`${code} has no contractual rate, so this security has none.`, `${code} não tem taxa do contrato, então este título não tem.`],
    adjustment: (code: string): Pair => [
        `${code} has no monetary adjustment, so this security has no adjustment start date.`,
        `${code} não tem atualização monetária, então não há data de início da atualização monetária.`,
    ],
    index: (code: string): Pair => [`${code} is a fixed-rate modality, so this security has no index.`, `${code} é uma modalidade prefixada, então este título não tem indexador.`],
    noEvents: (code: string): Pair => [
        `${code} allows no event, so this security has none: on the maturity date, the issuer pays any accrued interest and repays the rest of the face value.`,
        `${code} não permite evento, então este título não tem nenhum: na data de vencimento, o emissor paga os juros acumulados, se houver, e o restante do valor nominal.`,
    ],
    empty: ['No event is registered for this security.', 'Nenhum evento está cadastrado para este título.'] as Pair,
};

export const SECTION = {
    identification: TEXT.identification,
    dates: ['Dates', 'Datas'],
    remuneration: ['Face value and remuneration', 'Valor nominal e remuneração'],
    events: ['Event schedule', 'Agenda de eventos'],
} satisfies Record<string, Pair>;

export const LABEL = {
    code: COLUMNS.code,
    name: COLUMNS.name,
    modality: TEXT.modality,
    issue: ['Issue date', 'Data de emissão'],
    start: ['Compounding start date', 'Data de início da rentabilidade'],
    maturity: TEXT.maturityDate,
    adjustment: TEXT.adjustmentStartDate,
    faceValue: ['Face value at issue (VNE)', 'Valor nominal de emissão (VNE)'],
    rate: ['Contractual rate (% p.a.)', 'Taxa do contrato (% a.a.)'],
    index: TEXT.index,
    percentage: ['Index percentage (%)', 'Percentual do indexador (%)'],
    eventDate: ['Event date', 'Data do evento'],
    eventType: ['Event type', 'Tipo de evento'],
    fraction: ['Amortization fraction (%)', 'Fração de amortização (%)'],
    base: ['Amortization base', 'Base de amortização'],
} satisfies Record<string, Pair>;

export const SECURITY_RANGE = {
    faceValue: ['Type a face value at issue (VNE) greater than 0.', 'Digite um valor nominal de emissão (VNE) maior que 0.'],
    rate: ['Type a rate greater than -100%, since a rate of -100% or less has no rate factor.', 'Digite uma taxa maior que -100%, porque uma taxa de -100% ou menos não tem fator da taxa.'],
    percentage: ['Type a percentage greater than 0%.', 'Digite um percentual maior que 0%.'],
    fraction: [
        'Type a fraction greater than 0% and less than 100%, since only the final amortization repays the whole face value.',
        'Digite uma fração maior que 0% e menor que 100%, porque só a amortização final paga todo o valor nominal.',
    ],
} satisfies Record<string, Pair>;

export const SECURITY = {
    new: ['New security', 'Novo título'],
    noWrite: ['Your account can read securities but not change them. Please ask for access to change them.', 'Sua conta pode ler títulos, mas não alterá-los. Peça acesso para alterá-los.'],
    notLoaded: ['Security not loaded', 'Título não carregado'],
    didNotLoad: ['The security did not load.', 'O título não carregou.'],
    backToList: ['Back to securities', 'Voltar aos títulos'],
    versionHistory: ['Version history', 'Histórico de versões'],
    save: ['Save security', 'Salvar título'],
    reload: ['Reload security', 'Recarregar título'],
    openTaken: ['Open that security', 'Abrir esse título'],
    reloadReplaces: ['The stored version will replace the values on this screen.', 'A versão armazenada vai substituir os valores desta tela.'],
    changeModalityTitle: ['Change modality?', 'Trocar modalidade?'],
    changeModality: ['Change modality', 'Trocar modalidade'],
    noModalityYet: ['No modality is registered yet. A security needs a registered modality.', 'Nenhuma modalidade está cadastrada ainda. Um título precisa de uma modalidade cadastrada.'],
    noIndexYet: ['No index is registered yet. A security with an index needs a registered index.', 'Nenhum indexador está cadastrado ainda. Um título com indexador precisa de um indexador cadastrado.'],
    modalityFirstForFields: ['Choose the modality first: its rules decide the fields of this section.', 'Escolha a modalidade primeiro: suas regras decidem os campos desta seção.'],
    modalityFirstForEvents: ['Choose the modality first: its rules decide the events of this security.', 'Escolha a modalidade primeiro: suas regras decidem os eventos deste título.'],
    dayCountOf: ['Day count convention of the ', 'Convenção de contagem de dias da '],
    addEvent: ['Add event', 'Incluir evento'],
    removeEvent: ['Remove event', 'Remover evento'],
    amortizationFraction: ['Amortization fraction', 'Fração de amortização'],
    onlyAmortization: ['Only an amortization has an amortization fraction.', 'Só uma amortização tem fração de amortização.'],
} satisfies Record<string, Pair>;

export const securityUnchanged = (version: number): Pair => [`Nothing changed, so the security is still version ${version}.`, `Nada mudou, então o título continua na versão ${version}.`];

export const securitySaved = (version: number): Pair => [`Security saved as version ${version}.`, `Título salvo como versão ${version}.`];

export const LOST = {
    rate: ['the contractual rate', 'a taxa do contrato'],
    adjustment: ['the adjustment start date', 'a data de início da atualização monetária'],
    index: ['the index', 'o indexador'],
    percentage: ['the index percentage', 'o percentual do indexador'],
    events: ['the events', 'os eventos'],
    eventType: ['the type of each event that the new modality does not allow', 'o tipo de cada evento que a nova modalidade não permite'],
    base: ['the amortization base', 'a base de amortização'],
} satisfies Record<string, Pair>;

export const SECURITY_LIST = {
    register: ['Register security', 'Cadastrar título'],
    searchByModality: ['Search by modality', 'Buscar por modalidade'],
    clearModality: ['Clear modality', 'Limpar modalidade'],
    searchByIndex: ['Search by index', 'Buscar por indexador'],
    clearIndex: ['Clear index', 'Limpar indexador'],
    noMatch: ['No security matches the search.', 'Nenhum título corresponde à busca.'],
    noneYet: [
        'No security is registered yet. A security needs a registered modality and, when it has an index, a registered index.',
        'Nenhum título está cadastrado ainda. Um título precisa de uma modalidade cadastrada e, quando tem indexador, de um indexador cadastrado.',
    ],
} satisfies Record<string, Pair>;

export const noSecurityCode = (search: string): Pair => [`No security code starts with “${search}”.`, `Nenhum título tem código que começa com “${search}”.`];

export const VERSION_HISTORY = {
    notLoaded: ['Version history not loaded', 'Histórico de versões não carregado'],
    didNotLoad: ['The version history did not load.', 'O histórico de versões não carregou.'],
    backToSecurity: ['Back to security', 'Voltar ao título'],
    versionNotLoaded: ['Version not loaded', 'Versão não carregada'],
    versionDidNotLoad: ['The version did not load.', 'A versão não carregou.'],
    empty: ['empty', 'vazio'],
    noEvents: ['This version has no events.', 'Esta versão não tem eventos.'],
} satisfies Record<string, Pair>;

export const noVersionText = (version: number): Pair => [`This security has no version ${version}.`, `Este título não tem versão ${version}.`];

export const wasText = (old: string, version: number): Pair => [`Was ${old} in version ${version}.`, `Era ${old} na versão ${version}.`];

export const wasIndexText = (code: string, percentage: string, version: number): Pair => [
    `Was ${code}, with an index percentage of ${percentage}, in version ${version}.`,
    `Era ${code}, com percentual do indexador de ${percentage}, na versão ${version}.`,
];

export const eventsDifferText = (version: number): Pair => [`The events differ from those of version ${version}.`, `Os eventos diferem dos da versão ${version}.`];
