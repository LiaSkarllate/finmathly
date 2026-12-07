import { read } from './http';
import type { CalculableSecurity, CalculationServiceApi, PriceResult } from './types';

export const calculationServiceApi: CalculationServiceApi = {
    listCalculableSecurities: async () => (await read<{ items: CalculableSecurity[] }>('GET', '/calculation/securities')).items,
    calculatePrices: (securityId, calculationDate, marketRate) =>
        read<PriceResult>('GET', `/calculation/securities/${encodeURIComponent(securityId)}/prices`, { query: { calculationDate, marketRate } }),
};
