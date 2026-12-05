import type { CallFailure } from '../api/types';
import { pick, type Language, type Pair } from './language';

export const DEFECT: Pair = [
    'because finmathly sent a request that the service could not accept. Please reload the page and try again; if it happens again, please contact support.',
    'porque o finmathly enviou um pedido que o serviço não pôde aceitar. Recarregue a página e tente de novo; se acontecer de novo, fale com o suporte.',
];

const DEFECTS = ['/problems/invalid-request', '/problems/precondition-required'];

export const SERVICE_FAILED: Pair = ['because the service failed and recorded the failure.', 'porque o serviço falhou e registrou a falha.'];

export function commonReason(failure: CallFailure, language: Language): string | null {
    const L = (english: string, portuguese: string) => pick(language, [english, portuguese]);
    if (failure.kind === 'ended') {
        return L('because your session ended. Please sign in again.', 'porque sua sessão terminou. Entre de novo.');
    }
    if (failure.kind === 'problem' && failure.problem.status === 403) {
        return L('because your account has no permission for it. Please ask for access.', 'porque sua conta não tem permissão para isso. Peça acesso.');
    }
    if (failure.kind === 'failed') {
        return `${pick(language, SERVICE_FAILED)} ${L('Please try again later.', 'Tente de novo mais tarde.')}`;
    }
    if (failure.kind === 'problem' && DEFECTS.includes(failure.problem.type)) return pick(language, DEFECT);
    return null;
}
