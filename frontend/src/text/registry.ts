import type { CallFailure, Problem } from '../api/types';
import { formatDate, formatDateTime, formatMonth, formatMonthName } from '../format/format';
import { commonReason, DEFECT, SERVICE_FAILED } from './access';
import { EVENT_TYPE } from './common';
import { pick, type Language, type Pair } from './language';
import { RULE_FIELD } from './modalities';
import { placesText } from './rules';

export type Change = 'securitySaved' | 'modalitySaved' | 'modalityDeleted' | 'indexSaved' | 'indexDeleted' | 'valueSaved';

const NOT_DONE: Record<Change, Pair> = {
    securitySaved: ['Security not saved', 'Título não salvo'],
    modalitySaved: ['Modality not saved', 'Modalidade não salva'],
    modalityDeleted: ['Modality not deleted', 'Modalidade não excluída'],
    indexSaved: ['Index not saved', 'Indexador não salvo'],
    indexDeleted: ['Index not deleted', 'Indexador não excluído'],
    valueSaved: ['Value not saved', 'Valor não salvo'],
};

const MAYBE_DONE: Record<Change, Pair> = {
    securitySaved: ['Security may not have been saved', 'Título pode não ter sido salvo'],
    modalitySaved: ['Modality may not have been saved', 'Modalidade pode não ter sido salva'],
    modalityDeleted: ['Modality may not have been deleted', 'Modalidade pode não ter sido excluída'],
    indexSaved: ['Index may not have been saved', 'Indexador pode não ter sido salvo'],
    indexDeleted: ['Index may not have been deleted', 'Indexador pode não ter sido excluído'],
    valueSaved: ['Value may not have been saved', 'Valor pode não ter sido salvo'],
};

const CHECK_FIRST: Record<Change, Pair> = {
    securitySaved: ['Please reload the security to see whether it was saved before you save it again.', 'Recarregue o título para ver se ele foi salvo antes de salvá-lo de novo.'],
    modalitySaved: ['Please reload the modality to see whether it was saved before you save it again.', 'Recarregue a modalidade para ver se ela foi salva antes de salvá-la de novo.'],
    modalityDeleted: ['Please check in the modalities, which were loaded again, whether it was deleted before you delete it again.', 'Confira nas modalidades, que foram carregadas de novo, se ela foi excluída antes de excluí-la de novo.'],
    indexSaved: ['Please reload the index to see whether it was saved before you save it again.', 'Recarregue o indexador para ver se ele foi salvo antes de salvá-lo de novo.'],
    indexDeleted: ['Please check in the indexes, which were loaded again, whether it was deleted before you delete it again.', 'Confira nos indexadores, que foram carregados de novo, se ele foi excluído antes de excluí-lo de novo.'],
    valueSaved: ['Please check in the values, which were loaded again, whether it was saved before you save it again.', 'Confira nos valores, que foram carregados de novo, se ele foi salvo antes de salvá-lo de novo.'],
};

const CHECK_NEW: Partial<Record<Change, Pair>> = {
    securitySaved: ['Please save it again: if it was saved, the error will say that its code is taken.', 'Salve-o de novo: se ele foi salvo, o erro vai dizer que o código já é usado.'],
    modalitySaved: ['Please save it again: if it was saved, the error will say that its code is taken.', 'Salve-a de novo: se ela foi salva, o erro vai dizer que o código já é usado.'],
    indexSaved: ['Please save it again: if it was saved, the error will say that its code is taken.', 'Salve-o de novo: se ele foi salvo, o erro vai dizer que o código já é usado.'],
};

const NO_LONGER_ALLOWED: Record<Change, Pair> = {
    securitySaved: ['because your account can no longer change securities. Please ask for access to change them.', 'porque sua conta não pode mais alterar títulos. Peça acesso para alterá-los.'],
    modalitySaved: ['because your account can no longer change modalities. Please ask for access to change them.', 'porque sua conta não pode mais alterar modalidades. Peça acesso para alterá-las.'],
    modalityDeleted: ['because your account can no longer change modalities. Please ask for access to change them.', 'porque sua conta não pode mais alterar modalidades. Peça acesso para alterá-las.'],
    indexSaved: ['because your account can no longer change indexes. Please ask for access to change them.', 'porque sua conta não pode mais alterar indexadores. Peça acesso para alterá-los.'],
    indexDeleted: ['because your account can no longer change indexes. Please ask for access to change them.', 'porque sua conta não pode mais alterar indexadores. Peça acesso para alterá-los.'],
    valueSaved: ['because your account can no longer change index values. Please ask for access to change them.', 'porque sua conta não pode mais alterar valores do indexador. Peça acesso para alterá-los.'],
};

const LOCKED_FIX: Partial<Record<Change, Pair>> = {
    modalitySaved: ['Please register a new modality with the new rules and move the securities to it.', 'Cadastre uma nova modalidade com as novas regras e mova os títulos para ela.'],
    modalityDeleted: ['Please move its securities to another modality before you delete it.', 'Mova os títulos dela para outra modalidade antes de excluí-la.'],
    indexSaved: ['Please register a new index with the changes.', 'Cadastre um novo indexador com as alterações.'],
    indexDeleted: ['Please open, from the screen of the index, the securities and the values that refer to it.', 'Abra, pela tela do indexador, os títulos e os valores que se referem a ele.'],
};

const GONE: Partial<Record<Change, Pair>> = {
    modalityDeleted: [
        'because it no longer exists: an earlier try or another user deleted it. Please return to the list of modalities.',
        'porque ela não existe mais: uma tentativa anterior ou outro usuário a excluiu. Volte para a lista de modalidades.',
    ],
    indexDeleted: [
        'because it no longer exists: an earlier try or another user deleted it. Please return to the list of indexes.',
        'porque ele não existe mais: uma tentativa anterior ou outro usuário o excluiu. Volte para a lista de indexadores.',
    ],
};

const noAnswer = (failure: CallFailure, language: Language) =>
    failure.kind === 'timeout'
        ? pick(language, ['because the server did not answer within 30 seconds.', 'porque o servidor não respondeu em 30 segundos.'])
        : pick(language, ['because the server did not answer.', 'porque o servidor não respondeu.']);

// Another user may delete a record between two reads of a screen, so a read that finds none is no defect of the frontend.
const NO_LONGER_EXISTS: Pair = ['the record no longer exists. Please reload the page.', 'o registro não existe mais. Recarregue a página.'];

export function readFailureText(what: Pair, failure: CallFailure, retry: Pair, language: Language): string {
    const common = commonReason(failure, language);
    if (common) return `${pick(language, what)}, ${common}`;
    if (failure.kind === 'problem' && failure.problem.type === '/problems/not-found') return `${pick(language, what)}${pick(language, [', because ', ', porque '])}${pick(language, NO_LONGER_EXISTS)}`;
    if (failure.kind === 'problem') return `${pick(language, what)}, ${pick(language, DEFECT)}`;
    return `${pick(language, what)}, ${noAnswer(failure, language)} ${pick(language, ['It may be busy or out of reach.', 'Ele pode estar ocupado ou fora de alcance.'])} ${pick(language, retry)}`;
}

export const RELOAD: Pair = ['Please reload the page.', 'Recarregue a página.'];
export const CHOOSE_AGAIN: Pair = ['Please choose it again.', 'Escolha-a de novo.'];
export const NOT_LOADED = {
    modalities: ['The modalities did not load.', 'As modalidades não carregaram.'],
    indexes: ['The indexes did not load.', 'Os indexadores não carregaram.'],
} satisfies Record<string, Pair>;
export const OPTIONS_NOT_LOADED = {
    modalities: ['Modalities not loaded', 'Modalidades não carregadas'],
    indexes: ['Indexes not loaded', 'Indexadores não carregados'],
} satisfies Record<string, Pair>;
export const SCROLL_AGAIN: Pair = ['Please scroll to try again.', 'Role a lista para tentar de novo.'];

export interface ChangeContext {
    readVersion?: number;
    indexCode?: string;
    referenceDate?: string;
    indexMonthly?: boolean;
    isNew?: boolean;
}

export function changeFailureText(change: Change, failure: CallFailure, language: Language, context: ChangeContext = {}): string {
    const L = (english: string, portuguese: string) => pick(language, [english, portuguese]);
    const check = pick(language, (context.isNew && CHECK_NEW[change]) || CHECK_FIRST[change]);
    if (failure.kind === 'failed') return `${pick(language, MAYBE_DONE[change])}, ${pick(language, SERVICE_FAILED)} ${check}`;
    if (failure.kind === 'problem' && failure.problem.status === 403) return `${pick(language, NOT_DONE[change])}, ${pick(language, NO_LONGER_ALLOWED[change])}`;
    const common = commonReason(failure, language);
    if (common) return `${pick(language, NOT_DONE[change])}, ${common}`;
    if (failure.kind !== 'problem') return `${pick(language, MAYBE_DONE[change])}, ${noAnswer(failure, language)} ${check}`;
    const p = failure.problem;
    const text = (value: unknown) => String(value ?? '');
    const when = (value: unknown) => {
        const shown = formatDateTime(text(value), language);
        return `${shown.date} ${L('at', 'às')} ${shown.time}`;
    };
    const not = pick(language, NOT_DONE[change]);
    const because = `${not}${L(', because ', ', porque ')}`;
    switch (p.type) {
        case '/problems/code-taken':
            return change === 'securitySaved'
                ? L(
                      `${not}. The code ${text(p.code)} belongs to a security last saved by ${text(p.updatedBy)} on ${when(p.updatedAt)}. Please open that security, or use another code.`,
                      `${not}. O código ${text(p.code)} pertence a um título salvo por último por ${text(p.updatedBy)} em ${when(p.updatedAt)}. Abra esse título, ou use outro código.`,
                  )
                : change === 'modalitySaved'
                  ? L(
                        `${not}. The code ${text(p.code)} belongs to a modality last saved by ${text(p.updatedBy)} on ${when(p.updatedAt)}. Please open that modality, or use another code.`,
                        `${not}. O código ${text(p.code)} pertence a uma modalidade salva por último por ${text(p.updatedBy)} em ${when(p.updatedAt)}. Abra essa modalidade, ou use outro código.`,
                    )
                  : L(
                        `${not}. The code ${text(p.code)} belongs to an index last saved by ${text(p.updatedBy)} on ${when(p.updatedAt)}. Please open that index, or use another code.`,
                        `${not}. O código ${text(p.code)} pertence a um indexador salvo por último por ${text(p.updatedBy)} em ${when(p.updatedAt)}. Abra esse indexador, ou use outro código.`,
                    );
        case '/problems/locked': {
            const fix = LOCKED_FIX[change];
            if (!fix) return `${not}, ${pick(language, DEFECT)}`;
            const reason = change.startsWith('modality')
                ? L(`securities now refer to ${text(p.code)}, so it can no longer be changed or deleted.`, `títulos agora se referem a ${text(p.code)}, então ela não pode mais ser alterada nem excluída.`)
                : L(`securities or values now refer to ${text(p.code)}, so it can no longer be changed or deleted.`, `títulos ou valores agora se referem a ${text(p.code)}, então ele não pode mais ser alterado nem excluído.`);
            return `${because}${reason} ${pick(language, fix)}`;
        }
        case '/problems/version-conflict':
            if (p.currentVersion === null) return `${not}, ${pick(language, DEFECT)}`;
            if (p.readVersion === null) {
                const code = text(context.indexCode);
                const reference = context.indexMonthly ? formatMonth(text(context.referenceDate), language) : formatDate(text(context.referenceDate), language);
                const again = context.indexMonthly ? L('Please type the month again to correct it.', 'Digite o mês de novo para corrigi-lo.') : L('Please type the date again to correct it.', 'Digite a data de novo para corrigi-lo.');
                return p.currentVersion === 1
                    ? L(
                          `${not}. The ${code} value for ${reference} already exists, added by ${text(p.updatedBy)} on ${when(p.updatedAt)}. ${again}`,
                          `${not}. O valor do ${code} de ${reference} já existe, incluído por ${text(p.updatedBy)} em ${when(p.updatedAt)}. ${again}`,
                      )
                    : L(
                          `${not}. The ${code} value for ${reference} already exists, saved as version ${text(p.currentVersion)} by ${text(p.updatedBy)} on ${when(p.updatedAt)}. ${again}`,
                          `${not}. O valor do ${code} de ${reference} já existe, salvo como versão ${text(p.currentVersion)} por ${text(p.updatedBy)} em ${when(p.updatedAt)}. ${again}`,
                      );
            }
            return change === 'securitySaved'
                ? L(
                      `${not}. Version ${text(p.currentVersion)} was saved by ${text(p.updatedBy)} on ${when(p.updatedAt)}, after you opened version ${text(p.readVersion ?? context.readVersion)}. Please note your changes, reload the security and apply them again.`,
                      `${not}. A versão ${text(p.currentVersion)} foi salva por ${text(p.updatedBy)} em ${when(p.updatedAt)}, depois que você abriu a versão ${text(p.readVersion ?? context.readVersion)}. Anote suas alterações, recarregue o título e aplique-as de novo.`,
                  )
                : change === 'modalitySaved'
                  ? L(
                        `${not}. ${text(p.updatedBy)} saved it on ${when(p.updatedAt)}, after you opened it. Please note your changes, reload the modality and apply them again.`,
                        `${not}. ${text(p.updatedBy)} a salvou em ${when(p.updatedAt)}, depois que você a abriu. Anote suas alterações, recarregue a modalidade e aplique-as de novo.`,
                    )
                  : change === 'indexSaved'
                    ? L(
                          `${not}. ${text(p.updatedBy)} saved it on ${when(p.updatedAt)}, after you opened it. Please note your changes, reload the index and apply them again.`,
                          `${not}. ${text(p.updatedBy)} o salvou em ${when(p.updatedAt)}, depois que você o abriu. Anote suas alterações, recarregue o indexador e aplique-as de novo.`,
                      )
                    : L(
                          `${not}. Version ${text(p.currentVersion)} of this value was saved by ${text(p.updatedBy)} on ${when(p.updatedAt)}, after you read version ${text(p.readVersion)}. Please correct it again.`,
                          `${not}. A versão ${text(p.currentVersion)} deste valor foi salva por ${text(p.updatedBy)} em ${when(p.updatedAt)}, depois que você leu a versão ${text(p.readVersion)}. Corrija-o de novo.`,
                      );
        case '/problems/not-found': {
            const gone = GONE[change];
            return gone ? `${not}, ${pick(language, gone)}` : because + pick(language, NO_LONGER_EXISTS);
        }
        default: {
            const rule = ruleText(p, language, context.indexMonthly === true);
            return rule ? because + rule : `${not}, ${pick(language, DEFECT)}`;
        }
    }
}

function ruleText(p: Problem, language: Language, monthly: boolean): string | null {
    const L = (english: string, portuguese: string) => pick(language, [english, portuguese]);
    const text = (value: unknown) => String(value ?? '');
    const d = (value: unknown) => formatDate(text(value), language);
    const m = text(p.modalityCode);
    const eventType = EVENT_TYPE[text(p.eventType)];
    const type = (english: boolean) => (eventType ? eventType[english ? 0 : 1].toLowerCase() : '');
    switch (p.type) {
        case '/problems/face-value-at-issue-not-positive':
            return L('the face value at issue (VNE) is not greater than 0. Please type a greater face value.', 'o valor nominal de emissão (VNE) não é maior que 0. Digite um valor nominal maior.');
        case '/problems/maturity-not-after-issue':
            return L(
                `the maturity date, ${d(p.maturityDate)}, is not after the issue date, ${d(p.issueDate)}. Please choose a later maturity date.`,
                `a data de vencimento, ${d(p.maturityDate)}, não é posterior à data de emissão, ${d(p.issueDate)}. Escolha uma data de vencimento posterior.`,
            );
        case '/problems/maturity-not-after-compounding-start':
            return L(
                `the maturity date, ${d(p.maturityDate)}, is not after the compounding start date, ${d(p.compoundingStartDate)}. Please choose a later maturity date.`,
                `a data de vencimento, ${d(p.maturityDate)}, não é posterior à data de início da rentabilidade, ${d(p.compoundingStartDate)}. Escolha uma data de vencimento posterior.`,
            );
        case '/problems/adjustment-start-after-compounding-start':
            return L(
                `the adjustment start date, ${d(p.adjustmentStartDate)}, is after the compounding start date, ${d(p.compoundingStartDate)}. Please choose an adjustment start date up to ${d(p.compoundingStartDate)}.`,
                `a data de início da atualização monetária, ${d(p.adjustmentStartDate)}, é posterior à data de início da rentabilidade, ${d(p.compoundingStartDate)}. Escolha uma data de início da atualização monetária até ${d(p.compoundingStartDate)}.`,
            );
        case '/problems/contractual-rate-required':
            return L(`${m} has a contractual rate, and this security has none. Please type its contractual rate.`, `${m} tem taxa do contrato, e este título não tem. Digite sua taxa do contrato.`);
        case '/problems/contractual-rate-not-allowed':
            return L(`${m} has no contractual rate, and this security has one. Please clear its contractual rate.`, `${m} não tem taxa do contrato, e este título tem. Apague sua taxa do contrato.`);
        case '/problems/contractual-rate-too-low':
            return L('a contractual rate of -100% or less has no rate factor. Please type a rate greater than -100%.', 'uma taxa do contrato de -100% ou menos não tem fator da taxa. Digite uma taxa maior que -100%.');
        case '/problems/index-required':
            return L(`${m} is not fixed-rate, and this security has no index. Please choose its index.`, `${m} não é prefixada, e este título não tem indexador. Escolha seu indexador.`);
        case '/problems/index-not-allowed':
            return L(`${m} is fixed-rate, and this security has an index. Please clear its index.`, `${m} é prefixada, e este título tem indexador. Apague seu indexador.`);
        case '/problems/index-percentage-not-positive':
            return L('the index percentage is not greater than 0%. Please type a greater index percentage.', 'o percentual do indexador não é maior que 0%. Digite um percentual maior.');
        case '/problems/index-percentage-required':
            return L('this security has an index and no index percentage. Please type its index percentage.', 'este título tem indexador e não tem percentual do indexador. Digite seu percentual do indexador.');
        case '/problems/index-percentage-not-allowed':
            return L('this security has an index percentage and no index. Please choose its index, or clear its index percentage.', 'este título tem percentual do indexador e não tem indexador. Escolha seu indexador, ou apague seu percentual do indexador.');
        case '/problems/modality-missing':
            return L('the modality of this security no longer exists. Please choose another modality.', 'a modalidade deste título não existe mais. Escolha outra modalidade.');
        case '/problems/index-missing':
            return L('the index of this security no longer exists. Please choose another index.', 'o indexador deste título não existe mais. Escolha outro indexador.');
        case '/problems/adjustment-start-required':
            return L(`${m} adjusts the face value by its index, and this security has no adjustment start date. Please type it.`, `${m} atualiza o valor nominal pelo indexador, e este título não tem data de início da atualização monetária. Digite-a.`);
        case '/problems/adjustment-start-not-allowed':
            return L(`${m} does not adjust the face value, and this security has an adjustment start date. Please clear it.`, `${m} não atualiza o valor nominal, e este título tem data de início da atualização monetária. Apague-a.`);
        case '/problems/too-many-decimal-places': {
            const most = Number(p.inputDecimalPlaces);
            if (p.field === 'faceValueAtIssue')
                return L(
                    `the face value at issue (VNE) has more than ${placesText(most, 'en-US')}, the most that the modality accepts. Please type fewer decimal places.`,
                    `o valor nominal de emissão (VNE) tem mais de ${placesText(most, 'pt-BR')}, o máximo que a modalidade aceita. Digite menos casas decimais.`,
                );
            const name: [string, string] =
                p.field === 'amortizationFraction'
                    ? [`the amortization fraction on ${d(p.eventDate)}`, `a fração de amortização de ${d(p.eventDate)}`]
                    : p.field === 'indexPercentage'
                      ? ['the index percentage', 'o percentual do indexador']
                      : ['the contractual rate', 'a taxa do contrato'];
            return L(
                `${name[0]} has more than ${placesText(most, 'en-US')} as a decimal, the most that the modality accepts. Please type fewer decimal places.`,
                `${name[1]} tem mais de ${placesText(most, 'pt-BR')} como decimal, o máximo que a modalidade aceita. Digite menos casas decimais.`,
            );
        }
        case '/problems/event-type-not-allowed':
            if (!eventType) return null;
            return L(`${m} does not allow the ${type(true)} event on ${d(p.eventDate)}. Please remove it.`, `${m} não permite o evento de ${type(false)} de ${d(p.eventDate)}. Remova-o.`);
        case '/problems/event-repeated':
            if (!eventType) return null;
            return L(`the event schedule has two ${type(true)} events on ${d(p.eventDate)}. Please remove one of them.`, `a agenda de eventos tem dois eventos de ${type(false)} em ${d(p.eventDate)}. Remova um deles.`);
        case '/problems/event-out-of-term':
            return L(
                `the event on ${d(p.eventDate)} is not after the issue date and the compounding start date and before the maturity date. Please move or remove it.`,
                `o evento de ${d(p.eventDate)} não fica depois da data de emissão e da data de início da rentabilidade e antes da data de vencimento. Mova-o ou remova-o.`,
            );
        case '/problems/amortization-fraction-out-of-range':
            return L(`the amortization fraction on ${d(p.eventDate)} is not greater than 0% and less than 100%. Please correct it.`, `a fração de amortização de ${d(p.eventDate)} não é maior que 0% e menor que 100%. Corrija-a.`);
        case '/problems/amortization-fraction-required':
            return L(`the amortization on ${d(p.eventDate)} has no amortization fraction. Please type its fraction.`, `a amortização de ${d(p.eventDate)} não tem fração de amortização. Digite sua fração.`);
        case '/problems/amortization-fraction-not-allowed':
            return L(`the event on ${d(p.eventDate)} is not an amortization and has an amortization fraction. Please clear its fraction.`, `o evento de ${d(p.eventDate)} não é amortização e tem fração de amortização. Apague sua fração.`);
        case '/problems/payment-and-capitalization-on-same-date':
            return L(
                `an interest payment and an interest capitalization fall on ${d(p.eventDate)}, and each pays or capitalizes the same interest. Please keep one of them.`,
                `um pagamento de juros e uma incorporação de juros caem em ${d(p.eventDate)}, e cada um paga ou incorpora os mesmos juros. Mantenha só um deles.`,
            );
        case '/problems/amortizations-repay-face-value':
            return L(
                'the amortization fractions on the face value at issue (VNE) add up to 100% or more, and only the final amortization repays the whole face value. Please lower them.',
                'as frações de amortização sobre o valor nominal de emissão (VNE) somam 100% ou mais, e só a amortização final paga todo o valor nominal. Reduza-as.',
            );
        case '/problems/amortization-base-required':
            return L('the event schedule has amortizations and no amortization base. Please choose it.', 'a agenda de eventos tem amortizações e nenhuma base de amortização. Escolha-a.');
        case '/problems/amortization-base-not-allowed':
            return L('the event schedule has no amortization, and the security has an amortization base. Please clear it.', 'a agenda de eventos não tem amortização, e o título tem base de amortização. Apague-a.');
        case '/problems/date-not-monthly-anniversary':
            return L(
                `${d(p.date)} is not a monthly anniversary of ${d(p.monthCountStartDate)}, and ${text(p.indexCode)} has one value a month. Please move it to a monthly anniversary.`,
                `${d(p.date)} não é aniversário mensal de ${d(p.monthCountStartDate)}, e o ${text(p.indexCode)} tem um valor por mês. Mova-a para um aniversário mensal.`,
            );
        case '/problems/interest-period-not-semiannual':
            return L(
                `the interest period from ${d(p.interestPeriodStartDate)} to ${d(p.interestPeriodEndDate)} does not last six months, as ${m} counts business days over a semiannual period. Please correct the interest events.`,
                `o período de juros de ${d(p.interestPeriodStartDate)} a ${d(p.interestPeriodEndDate)} não dura seis meses, e ${m} conta dias úteis sobre período semestral. Corrija os eventos de juros.`,
            );
        case '/problems/snapshot-too-large':
            return L('the security has too many events to be stored. Please register fewer events.', 'o título tem eventos demais para ser guardado. Cadastre menos eventos.');
        case '/problems/modality-rule-inconsistent': {
            const field = RULE_FIELD.get(text(p.field));
            if (!field) return null;
            return L(`the rules of the modality contradict each other in the field “${field[0]}”. Please correct them.`, `as regras da modalidade se contradizem no campo “${field[1]}”. Corrija-as.`);
        }
        case '/problems/reference-date-not-first-of-month':
            return L(
                `${d(p.referenceDate)} is not the first day of a month, and ${text(p.indexCode)} has one value a month. Please type the month.`,
                `${d(p.referenceDate)} não é o primeiro dia de um mês, e o ${text(p.indexCode)} tem um valor por mês. Digite o mês.`,
            );
        case '/problems/reference-date-not-business-day':
            return L(
                `${d(p.referenceDate)} is not a business day, and ${text(p.indexCode)} has one value per business day. Please type the date of a business day.`,
                `${d(p.referenceDate)} não é dia útil, e o ${text(p.indexCode)} tem um valor por dia útil. Digite a data de um dia útil.`,
            );
        case '/problems/reference-date-in-future': {
            const index = text(p.indexCode);
            if (monthly) {
                const month = (value: unknown) => formatMonth(text(value), language);
                return L(
                    `${month(p.referenceDate)} has not ended, so the ${index} value for that month cannot be published yet. Please type a month up to ${month(p.latestAllowedReferenceDate)}.`,
                    `${month(p.referenceDate)} ainda não terminou, então o valor do ${index} desse mês ainda não pode ser publicado. Digite um mês até ${month(p.latestAllowedReferenceDate)}.`,
                );
            }
            return L(
                `${d(p.referenceDate)} is in the future, so the ${index} value for that date cannot be published yet. Please type a date up to ${d(p.latestAllowedReferenceDate)}.`,
                `${d(p.referenceDate)} está no futuro, então o valor do ${index} dessa data ainda não pode ser publicado. Digite uma data até ${d(p.latestAllowedReferenceDate)}.`,
            );
        }
        case '/problems/date-outside-holiday-calendar':
            return L(
                `${d(p.date)} is outside the years of the holiday calendar, so finmathly cannot tell whether it is a business day. Please type a date from ${d(p.firstCoveredDate)} to ${d(p.lastCoveredDate)}.`,
                `${d(p.date)} está fora dos anos do calendário de feriados, então o finmathly não sabe se é dia útil. Digite uma data de ${d(p.firstCoveredDate)} a ${d(p.lastCoveredDate)}.`,
            );
        case '/problems/index-value-out-of-range':
            return p.valueType === 'MONTHLY_INDEX_NUMBER'
                ? L('a monthly index number must be greater than 0. Please type a greater value.', 'um número-índice mensal precisa ser maior que 0. Digite um valor maior.')
                : L('a daily rate of -100% or less is not a rate. Please type a rate greater than -100%.', 'uma taxa diária de -100% ou menos não é uma taxa. Digite uma taxa maior que -100%.');
        default:
            return null;
    }
}

export const referenceText = (referenceDate: string, monthly: boolean, language: Language) => (monthly ? formatMonthName(referenceDate, language) : formatDate(referenceDate, language));
