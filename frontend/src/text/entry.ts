import type { Permission } from '../session/Session';
import type { Pair } from './language';

export const LANDING = {
    heading: ['Calculate the prices of Brazilian fixed-income securities and see every step.', 'Calcule os preços de títulos de renda fixa brasileiros e veja cada passo.'],
    lead: [
        'A reference system that records securities, such as government bonds, debentures and bank deposit certificates, with their contractual rules, and calculates their prices for any applicable date.',
        'Um sistema de referência que registra títulos, como títulos públicos, debêntures e certificados de depósito bancário, com suas regras contratuais, e calcula seus preços para qualquer data aplicável.',
    ],
    calculates: ['What finmathly calculates', 'O que o finmathly calcula'],
    calculatesPar: [
        'the par unit price (PU par) of every security with a contractual rate, an index or both, from the historical values of its index;',
        'o PU ao par de todo título com taxa do contrato, indexador ou ambos, a partir dos valores históricos do seu indexador;',
    ],
    calculatesUnit: ['the unit price (PU) of a fixed-rate security, at the market rate that you type.', 'o preço unitário (PU) de um título prefixado, à taxa de mercado que você digita.'],
    leavesOut: ['What it does not calculate', 'O que ele não calcula'],
    leavesOutUnit: ['the unit price (PU) of a security with an index, which is out of its scope.', 'o preço unitário (PU) de um título com indexador, que está fora do seu escopo.'],
    checkable: ['What makes each price checkable', 'O que torna cada preço conferível'],
    checkableDetails: ['every price comes with its details;', 'todo preço vem com seus detalhes;'],
    checkableVersion: [
        'each result names the version of the security that it used, and the rules of its modality at that moment.',
        'cada resultado mostra a versão do título que usou e as regras da sua modalidade naquele momento.',
    ],
} satisfies Record<string, Pair>;

export const NO_ACCESS = {
    title: ['No access', 'Sem acesso'],
    home: ['Go to the home of your account', 'Ir para a tela inicial da sua conta'],
} satisfies Record<string, Pair>;

export const NO_ACCESS_REASON: Record<Permission | 'none', Pair> = {
    'calculation:read': ['Your account cannot open the price calculation. Please ask for access to it.', 'Sua conta não pode abrir o cálculo de preços. Peça acesso a ele.'],
    'registry:read': ['Your account cannot open the registry. Please ask for access to it.', 'Sua conta não pode abrir os cadastros. Peça acesso a eles.'],
    'registry:write': ['Your account cannot register records. Please ask for access to change the registry.', 'Sua conta não pode cadastrar registros. Peça acesso para alterar os cadastros.'],
    none: ['Your account has no access to finmathly yet. Please ask for access.', 'Sua conta ainda não tem acesso ao finmathly. Peça acesso.'],
};
