import type { Pair } from './language';

export const LANGUAGE_OPTION = {
    portuguese: ['PT', 'PT'],
    portugueseName: ['Português', 'Português'],
    english: ['EN', 'EN'],
    englishName: ['English', 'English'],
} satisfies Record<string, Pair>;

export const LOADING: Pair = ['Loading…', 'Carregando…'];
export const STILL_LOADING: Pair = ['Still loading…', 'Ainda carregando…'];

export const DISCARD = {
    title: ['Discard changes?', 'Descartar alterações?'],
    body: ['The changes on this screen have not been saved.', 'As alterações desta tela não foram salvas.'],
    confirm: ['Discard changes', 'Descartar alterações'],
    cancel: ['Keep editing', 'Continuar editando'],
} satisfies Record<string, Pair>;

export const DECIMAL: Pair = ['Decimal =', 'Decimal ='];
export const decimalText = (reference: string): Pair => [`Decimal = ${reference}`, `Decimal = ${reference}`];

export const AUDIT = {
    title: ['Audit', 'Auditoria'],
    createdBy: ['Created by', 'Criado por'],
    createdAt: ['Created at', 'Criado em'],
    updatedBy: ['Updated by', 'Atualizado por'],
    updatedAt: ['Updated at', 'Atualizado em'],
} satisfies Record<string, Pair>;

export const STATUS: Record<'modality' | 'index', { locked: Pair; action: Pair; open: Pair; unused: Pair; link?: Pair }> = {
    modality: {
        locked: ['Securities refer to this modality, so it cannot be changed or deleted. Each security is calculated with the copy of these rules made when it was saved, and a change here would not reach that copy.', 'Títulos se referem a esta modalidade, então ela não pode ser alterada nem excluída. Cada título é calculado com a cópia destas regras feita quando ele foi salvo, e uma mudança aqui não chegaria a essa cópia.'],
        action: [' To change its rules, please register a new modality and move the securities to it.', ' Para mudar suas regras, cadastre uma nova modalidade e mova os títulos para ela.'],
        open: ['No security refers to this modality yet, so it can be changed or deleted.', 'Nenhum título se refere a esta modalidade ainda, então ela pode ser alterada ou excluída.'],
        unused: ['No security refers to this modality yet.', 'Nenhum título se refere a esta modalidade ainda.'],
        link: ['Securities of this modality', 'Títulos desta modalidade'],
    },
    index: {
        locked: ['Securities or values refer to this index, so it cannot be changed or deleted. Each of them is used with the copy of the index value type made when it was saved, and a change here would not reach that copy.', 'Títulos ou valores se referem a este indexador, então ele não pode ser alterado nem excluído. Cada um deles é usado com a cópia do tipo de valor do indexador feita quando foi salvo, e uma mudança aqui não chegaria a essa cópia.'],
        action: [' Its values can still be added and corrected.', ' Seus valores ainda podem ser incluídos e corrigidos.'],
        open: ['No security or value refers to this index yet, so it can be changed or deleted.', 'Nenhum título nem valor se refere a este indexador ainda, então ele pode ser alterado ou excluído.'],
        unused: ['No security or value refers to this index yet.', 'Nenhum título nem valor se refere a este indexador ainda.'],
    },
};

const FEMININE = new Set(['base', 'casas', 'classe', 'convenção', 'data', 'fração', 'incidência', 'modalidade', 'regra', 'taxa']);

const named = (label: string) => (label.charAt(0).toLowerCase() + label.slice(1)).replace(/ \((?![A-Z])[^)]*\)/, '');

function withArticle(portuguese: string) {
    const noun = portuguese.split(' ')[0].toLowerCase();
    const article = FEMININE.has(noun) ? 'a' : 'o';
    return `${noun.endsWith('s') ? `${article}s` : article} ${named(portuguese)}`;
}

export const requiredText = ([english, portuguese]: Pair): Pair => [`Type the ${named(english)}.`, `Digite ${withArticle(portuguese)}.`];

export const chooseText = ([english, portuguese]: Pair): Pair => [`Choose the ${named(english)}.`, `Escolha ${withArticle(portuguese)}.`];

export type Lost = { names: Pair; feminine?: boolean; plural?: boolean };

export function clearedText(lost: Lost[]): Pair {
    const list = (names: string[], and: string) => (names.length > 1 ? `${names.slice(0, -1).join(', ')} ${and} ${names[names.length - 1]}` : names[0]);
    const capital = (text: string) => text.charAt(0).toUpperCase() + text.slice(1);
    const plural = lost.length > 1 || lost.some((item) => item.plural);
    const ending = `${lost.every((item) => item.feminine) ? 'a' : 'o'}${plural ? 's' : ''}`;
    return [
        `${capital(list(lost.map((item) => item.names[0]), 'and'))} will be cleared.`,
        `${capital(list(lost.map((item) => item.names[1]), 'e'))} ${plural ? 'serão' : 'será'} apagad${ending}.`,
    ];
}

export const LIST = {
    searchByCode: ['Search by code', 'Buscar por código'],
    clearSearch: ['Clear search', 'Limpar busca'],
} satisfies Record<string, Pair>;

export const pluralEnding = (feminine: boolean) => (feminine ? 'as' : 'os');

export const recordsFound = (count: number, more: boolean, ending: string): Pair =>
    count ? [`${count} found${more ? ', more as you scroll' : ''}.`, `${count} encontrad${ending}${more ? ', mais ao rolar' : ''}.`] : ['No record found.', 'Nenhum registro encontrado.'];

export const recordsNotLoaded = (name: Pair, ending: string): Pair => [`${name[0]} not loaded`, `${name[1]} não carregad${ending}`];

export const moreRecordsLoaded = (count: number, ending: string): Pair => [`${count} more loaded.`, `Mais ${count} carregad${ending}.`];

export const moreRecordsNotLoaded = (title: Pair, ending: string): Pair => [`More ${title[0].toLowerCase()} not loaded`, `Mais ${title[1].toLowerCase()} não carregad${ending}`];

export const listNotLoaded = (plural: string, feminine: boolean): Pair => [`The ${plural} did not load.`, `${feminine ? 'As' : 'Os'} ${plural} não carregaram.`];
