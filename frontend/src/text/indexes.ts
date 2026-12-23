import { COLUMNS } from './common';
import { moreRecordsLoaded, moreRecordsNotLoaded, pluralEnding, recordsFound, recordsNotLoaded } from './components';
import type { Language, Pair } from './language';

export const LABEL = {
    code: COLUMNS.code,
    name: COLUMNS.name,
    valueType: ['Index value type', 'Tipo de valor do indexador'],
} satisfies Record<string, Pair>;

export const INDEX = {
    new: ['New index', 'Novo indexador'],
    noWrite: ['Your account can read indexes but not change them. Please ask for access to change them.', 'Sua conta pode ler indexadores, mas não alterá-los. Peça acesso para alterá-los.'],
    notLoaded: ['Index not loaded', 'Indexador não carregado'],
    didNotLoad: ['The index did not load.', 'O indexador não carregou.'],
    backToList: ['Back to indexes', 'Voltar aos indexadores'],
    latestValues: ['Latest values', 'Últimos valores'],
    save: ['Save index', 'Salvar indexador'],
    reload: ['Reload index', 'Recarregar indexador'],
    openTaken: ['Open that index', 'Abrir esse indexador'],
    reloadReplaces: ['The stored index will replace your changes on this screen.', 'O indexador armazenado vai substituir suas alterações nesta tela.'],
    deleteTitle: ['Delete index?', 'Excluir indexador?'],
    delete: ['Delete index', 'Excluir indexador'],
    keep: ['Keep index', 'Manter indexador'],
    valuesAfterSave: ['You can add values once you save the index.', 'Você pode incluir valores depois de salvar o indexador.'],
} satisfies Record<string, Pair>;

export const indexUnchanged = (code: string): Pair => [`Nothing changed in index ${code}.`, `Nada mudou no indexador ${code}.`];

export const indexSaved = (code: string): Pair => [`Index ${code} saved.`, `Indexador ${code} salvo.`];

export const deleteIndexBody = (code: string): Pair => [`${code} will be deleted. It has no values and no security refers to it.`, `${code} será excluído. Ele não tem valores e nenhum título se refere a ele.`];

export const indexDeleted = (code: string): Pair => [`Index ${code} deleted.`, `Indexador ${code} excluído.`];

export const allValuesOf = (code: string): Pair => [`All values of ${code}`, `Todos os valores do ${code}`];

export const INDEX_LIST = {
    register: ['Register index', 'Cadastrar indexador'],
    latestReferenceDate: ['Latest reference date', 'Última data de referência'],
    noValues: ['No values', 'Sem valores'],
} satisfies Record<string, Pair>;

export const noIndexCode = (search: string): Pair => [`No index code starts with “${search}”.`, `Nenhum indexador tem código que começa com “${search}”.`];

export const VALUES: Pair = ['Values', 'Valores'];

const ending = pluralEnding(false);

export const VALUE_LIST = {
    notLoaded: recordsNotLoaded(VALUES, ending),
    moreNotLoaded: moreRecordsNotLoaded(VALUES, ending),
    didNotLoad: ['The values did not load.', 'Os valores não carregaram.'],
    noValues: ['This index has no values yet. Once it has one, nobody can change or delete the index.', 'Este indexador ainda não tem valores. Depois que tiver um, ninguém poderá alterar nem excluir o indexador.'],
    backToIndex: ['Back to index', 'Voltar ao indexador'],
    referenceDate: ['Reference date', 'Data de referência'],
    referenceMonth: ['Reference date (month)', 'Data de referência (mês)'],
    indexValue: ['Index value', 'Valor do indexador'],
    indexRate: ['Index value (% p.a.)', 'Valor do indexador (% a.a.)'],
    rateSample: ['00.000000% p.a.', '00,000000% a.a.'],
    correctDate: ['Type a date already listed to correct its value.', 'Digite uma data já listada para corrigir seu valor.'],
    correctMonth: ['Type a month already listed to correct its value.', 'Digite um mês já listado para corrigir seu valor.'],
    save: ['Save value', 'Salvar valor'],
    searchByReferenceDate: ['Search by reference date', 'Buscar por data de referência'],
    historyNotLoaded: ['History not loaded', 'Histórico não carregado'],
} satisfies Record<string, Pair>;

export const VALUE_RANGE = {
    monthly: ['Type a value greater than 0.', 'Digite um valor maior que 0.'],
    daily: ['Type a rate greater than -100%.', 'Digite uma taxa maior que -100%.'],
} satisfies Record<string, Pair>;

export const HISTORY: Record<'show' | 'hide' | 'loading' | 'stillLoading', Pair> = {
    show: ['Show history', 'Mostrar histórico'],
    hide: ['Hide history', 'Ocultar histórico'],
    loading: ['Loading', 'Carregando'],
    stillLoading: ['Still loading', 'Ainda carregando'],
};

export const valuesFound = (count: number, more: boolean): Pair => (count ? recordsFound(count, more, ending) : ['No value found.', 'Nenhum valor encontrado.']);

export const moreValuesLoaded = (count: number): Pair => moreRecordsLoaded(count, ending);

export const valueUnchanged = (code: string, when: string, version: number): Pair => [
    `Nothing changed, so the ${code} value for ${when} is still version ${version}.`,
    `Nada mudou, então o valor do ${code} de ${when} continua na versão ${version}.`,
];

export const valueSaved = (code: string, when: string, version: number): Pair => [`${code} value for ${when} saved as version ${version}.`, `Valor do ${code} de ${when} salvo como versão ${version}.`];

export const noValueFor = (code: string, shown: (language: Language) => string): Pair => [`${code} has no value for ${shown('en-US')}.`, `O ${code} não tem valor para ${shown('pt-BR')}.`];
