import type { CalculableSecurity, CallFailure, Problem } from '../api/types';
import { formatDate, formatMonth, formatMonthName } from '../format/format';
import { commonReason, DEFECT } from './access';
import { percentPlacesRequest } from './inputs';
import { TEXT } from './common';
import { pick, type Language, type Pair } from './language';
import { placesText } from './rules';

export function failureText(what: Pair, failure: CallFailure, retry: Pair, language: Language, security?: CalculableSecurity): string {
    const L = (english: string, portuguese: string) => pick(language, [english, portuguese]);
    const common = commonReason(failure, language);
    if (common) return `${pick(language, what)}, ${common}`;
    if (failure.kind === 'problem') return problemText(failure.problem, language, security) ?? `${pick(language, what)}, ${pick(language, DEFECT)}`;
    const because =
        failure.kind === 'timeout'
            ? L('because the server did not answer within 30 seconds.', 'porque o servidor não respondeu em 30 segundos.')
            : L('because the server did not answer.', 'porque o servidor não respondeu.');
    return `${pick(language, what)}, ${because} ${L('It may be busy or out of reach.', 'Ele pode estar ocupado ou fora de alcance.')} ${pick(language, retry)}`;
}

export const CALCULATE_AGAIN: Pair = ['Please press Enter in a field to calculate again.', 'Pressione Enter em um campo para calcular de novo.'];
export const RELOAD_PAGE: Pair = ['Please reload the page.', 'Recarregue a página.'];

const text = (value: unknown) => String(value ?? '');

function problemText(problem: Problem, language: Language, security?: CalculableSecurity): string | null {
    const L = (english: string, portuguese: string) => pick(language, [english, portuguese]);
    const date = (value: unknown) => formatDate(text(value), language);
    const code = text(problem.securityCode);
    const index = text(problem.indexCode);
    const monthly = security?.index?.valueType === 'MONTHLY_INDEX_NUMBER';
    const reference = (value: unknown) => (monthly ? formatMonth(text(value), language) : date(value));
    const notCalculated = pick(language, TEXT.pricesNotCalculated) + L(', because ', ', porque ');
    const day = date(problem.calculationDate);

    switch (problem.type) {
        case '/problems/calculation-date-before-issue':
            return notCalculated + L(
                `${day} is before the issue date of ${code}, ${date(problem.issueDate)}. Please choose a later calculation date.`,
                `${day} é anterior à data de emissão de ${code}, ${date(problem.issueDate)}. Escolha uma data do cálculo posterior.`,
            );
        case '/problems/calculation-date-before-compounding-start':
            return notCalculated + L(
                `${day} is before the compounding start date of ${code}, ${date(problem.compoundingStartDate)}. Please choose a later calculation date.`,
                `${day} é anterior à data de início da rentabilidade de ${code}, ${date(problem.compoundingStartDate)}. Escolha uma data do cálculo posterior.`,
            );
        case '/problems/calculation-date-not-before-maturity':
            return notCalculated + L(
                `${day} is not before the maturity date of ${code}, ${date(problem.maturityDate)}. Please choose an earlier calculation date.`,
                `${day} não é anterior à data de vencimento de ${code}, ${date(problem.maturityDate)}. Escolha uma data do cálculo anterior.`,
            );
        case '/problems/calculation-date-not-monthly-anniversary': {
            const origin = security?.modality.indexFactorApplication === 'OUTSTANDING_FACE_VALUE'
                ? L('adjustment start date', 'data de início da atualização monetária')
                : L('compounding start date', 'data de início da rentabilidade');
            const near = [problem.previousAnniversary, problem.nextAnniversary]
                .map(text)
                .filter((d) => d)
                .map((d) => date(d));
            return notCalculated + L(
                `${date(problem.date)} is not a monthly anniversary of the ${origin} of ${code}, ${date(problem.monthCountStartDate)}, and ${index} has one value a month. Please choose a calculation date on a monthly anniversary${near.length ? ', such as ' + near.join(' or ') : ''}.`,
                `${date(problem.date)} não é aniversário mensal da ${origin} de ${code}, ${date(problem.monthCountStartDate)}, e o ${index} tem um valor por mês. Escolha uma data do cálculo num aniversário mensal${near.length ? ', como ' + near.join(' ou ') : ''}.`,
            );
        }
        case '/problems/index-value-missing': {
            const needed = L(`No ${index} value for ${reference(problem.missingReferenceDate)}, needed for ${date(problem.date)}.`, `Não há valor do ${index} para ${reference(problem.missingReferenceDate)}, necessário para ${date(problem.date)}.`);
            if (!problem.latestReferenceDate) return `${needed} ${L(`${index} has no values yet. Please register its values.`, `O ${index} ainda não tem valores. Cadastre seus valores.`)}`;
            const until = (value: string) =>
                monthly ? L(`, or use a calculation date on a monthly anniversary up to ${value}`, `, ou use uma data do cálculo num aniversário mensal até ${value}`) : L(`, or use a calculation date up to ${value}`, `, ou use uma data do cálculo até ${value}`);
            const orUntil = problem.latestUsableDate ? until(date(problem.latestUsableDate)) : '';
            if (text(problem.missingReferenceDate) < text(problem.latestReferenceDate)) {
                const gap = L(`That value is missing among the registered ones, which go up to ${reference(problem.latestReferenceDate)}.`, `Esse valor falta entre os cadastrados, que vão até ${reference(problem.latestReferenceDate)}.`);
                return `${needed} ${gap} ${L('Please register it', 'Cadastre-o')}${orUntil}.`;
            }
            const last = L(`The last published value is for ${reference(problem.latestReferenceDate)}.`, `O último valor publicado é de ${reference(problem.latestReferenceDate)}.`);
            const missing = monthly ? formatMonthName(text(problem.missingReferenceDate), language) : reference(problem.missingReferenceDate);
            const register = monthly ? L(`Please register the ${missing} value once it is published`, `Cadastre o valor de ${missing} quando for publicado`) : L(`Please register the value for ${missing} once it is published`, `Cadastre o valor de ${missing} quando for publicado`);
            return `${needed} ${last} ${register}${orUntil}.`;
        }
        case '/problems/date-outside-holiday-calendar':
            return notCalculated + L(
                `the count of business days reaches ${date(problem.date)}, outside the years of the holiday calendar, so finmathly cannot tell whether that date is a business day. Please check that the dates of ${code} and the calculation date fall between ${date(problem.firstCoveredDate)} and ${date(problem.lastCoveredDate)}.`,
                `a contagem de dias úteis chega a ${date(problem.date)}, fora dos anos do calendário de feriados, então o finmathly não sabe se essa data é dia útil. Confira se as datas de ${code} e a data do cálculo ficam entre ${date(problem.firstCoveredDate)} e ${date(problem.lastCoveredDate)}.`,
            );
        case '/problems/index-period-factor-not-positive':
            return notCalculated + L(
                `the period factor of ${index} ending on ${date(problem.referenceDate)} is zero or negative. Please check the values of ${index} and the index percentage of ${code}.`,
                `o fator do período do ${index} que termina em ${date(problem.referenceDate)} é zero ou negativo. Confira os valores do ${index} e o percentual do indexador de ${code}.`,
            );
        case '/problems/outstanding-face-value-not-positive':
            return notCalculated + L(
                `the amortization of ${code} on ${date(problem.eventDate)} would leave its outstanding face value (VNe) at zero or below. Please correct the event schedule of ${code}.`,
                `a amortização de ${code} em ${date(problem.eventDate)} deixaria seu saldo do valor nominal (VNe) zerado ou negativo. Corrija a agenda de eventos de ${code}.`,
            );
        case '/problems/debt-negative':
            return notCalculated + L(
                `the amortization of ${code} on ${date(problem.eventDate)} would leave its debt negative. Please correct the event schedule or the contractual rate of ${code}.`,
                `a amortização de ${code} em ${date(problem.eventDate)} deixaria sua dívida negativa. Corrija a agenda de eventos ou a taxa do contrato de ${code}.`,
            );
        case '/problems/divisor-cut-to-zero': {
            const modality = text(problem.modalityCode);
            const places = Number(problem.intermediateDecimalPlaces);
            return notCalculated + L(
                `the calculation of ${code} would divide by a value, such as a factor or a discount, that becomes 0 once the intermediate cut rule of its modality, ${modality}, cuts it at ${placesText(places, 'en-US')}. Please move ${code} to a modality with more intermediate decimal places.`,
                `o cálculo de ${code} dividiria por um valor, como um fator ou um desconto, que fica 0 quando a regra de corte intermediária da sua modalidade, ${modality}, o corta em ${placesText(places, 'pt-BR')}. Mova ${code} para uma modalidade com mais casas decimais intermediárias.`,
            );
        }
        case '/problems/market-rate-too-low':
            return notCalculated + L(
                'a market rate of -100% or less has no unit price (PU). Please type a rate greater than -100%.',
                'uma taxa de mercado de -100% ou menos não tem preço unitário (PU). Digite uma taxa maior que -100%.',
            );
        case '/problems/market-rate-too-many-decimal-places': {
            const places = Number(problem.inputDecimalPlaces);
            return notCalculated + L(
                `the market rate has more than ${placesText(places, 'en-US')} as a decimal, the most that the modality of ${code} accepts. ${percentPlacesRequest(places, 'en-US')}`,
                `a taxa de mercado tem mais de ${placesText(places, 'pt-BR')} como decimal, o máximo que a modalidade de ${code} aceita. ${percentPlacesRequest(places, 'pt-BR')}`,
            );
        }
        case '/problems/market-rate-not-allowed':
            return notCalculated + L(
                `${code} is not fixed-rate, so it has no unit price (PU) and takes no market rate. Please calculate it without a market rate.`,
                `${code} não é prefixado, então não tem preço unitário (PU) e não aceita taxa de mercado. Calcule-o sem taxa de mercado.`,
            );
        case '/problems/par-unit-price-not-available':
            return notCalculated + L(
                `${code} is fixed-rate and has no contractual rate, so it has no par unit price (PU par). Please type a market rate to calculate its unit price (PU).`,
                `${code} é prefixado e não tem taxa do contrato, então não tem PU ao par. Digite uma taxa de mercado para calcular seu preço unitário (PU).`,
            );
        case '/problems/not-found':
            return notCalculated + L(
                'the security is no longer in the calculation service. Please reload the page and choose a security.',
                'o título não está mais no serviço de cálculo. Recarregue a página e escolha um título.',
            );
        default:
            return null;
    }
}
