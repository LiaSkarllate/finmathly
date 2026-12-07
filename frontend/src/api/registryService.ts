import { read, send } from './http';
import type { Index, IndexSummary, IndexValue, IndexValueVersion, Modality, ModalitySummary, Page, RegistryServiceApi, Security, SecuritySummary, SecurityVersion, SecurityVersionSummary } from './types';

const id = encodeURIComponent;
const tag = (version: number) => `"${version}"`;

const afterPage = async <T>(path: string, query: Record<string, string | number | null | undefined>): Promise<Page<T>> => {
    const page = await read<{ items: T[]; nextAfter: string | null }>('GET', path, { query });
    return { items: page.items, next: page.nextAfter };
};

export const registryServiceApi: RegistryServiceApi = {
    listModalities: (query) => afterPage<ModalitySummary>('/registry/modalities', query),
    createModality: (input) => read<Modality>('POST', '/registry/modalities', { body: input }),
    getModality: (modalityId) => read<Modality>('GET', `/registry/modalities/${id(modalityId)}`),
    replaceModality: (modalityId, input, readVersion) => read<Modality>('PUT', `/registry/modalities/${id(modalityId)}`, { body: input, headers: { 'If-Match': tag(readVersion) } }),
    deleteModality: async (modalityId) => {
        await send('DELETE', `/registry/modalities/${id(modalityId)}`);
    },

    listIndexes: (query) => afterPage<IndexSummary>('/registry/indexes', query),
    createIndex: (input) => read<Index>('POST', '/registry/indexes', { body: input }),
    getIndex: (indexId) => read<Index>('GET', `/registry/indexes/${id(indexId)}`),
    replaceIndex: (indexId, input, readVersion) => read<Index>('PUT', `/registry/indexes/${id(indexId)}`, { body: input, headers: { 'If-Match': tag(readVersion) } }),
    deleteIndex: async (indexId) => {
        await send('DELETE', `/registry/indexes/${id(indexId)}`);
    },

    listIndexValues: async (indexId, query) => {
        const page = await read<{ items: IndexValue[]; nextBefore: string | null }>('GET', `/registry/indexes/${id(indexId)}/values`, { query });
        return { items: page.items, next: page.nextBefore };
    },
    getIndexValue: (indexId, referenceDate) => read<IndexValue>('GET', `/registry/indexes/${id(indexId)}/values/${id(referenceDate)}`),
    putIndexValue: async (indexId, referenceDate, value, readVersion) => {
        const response = await send('PUT', `/registry/indexes/${id(indexId)}/values/${id(referenceDate)}`, {
            body: { value },
            headers: readVersion === null ? { 'If-None-Match': '*' } : { 'If-Match': tag(readVersion) },
        });
        return { created: response.status === 201, value: (await response.json()) as IndexValue };
    },
    listIndexValueVersions: async (indexId, referenceDate) =>
        (await read<{ items: IndexValueVersion[] }>('GET', `/registry/indexes/${id(indexId)}/values/${id(referenceDate)}/versions`)).items,

    listSecurities: (query) => afterPage<SecuritySummary>('/registry/securities', query),
    createSecurity: (input) => read<Security>('POST', '/registry/securities', { body: input }),
    getSecurity: (securityId) => read<Security>('GET', `/registry/securities/${id(securityId)}`),
    replaceSecurity: (securityId, input, readVersion) => read<Security>('PUT', `/registry/securities/${id(securityId)}`, { body: input, headers: { 'If-Match': tag(readVersion) } }),
    listSecurityVersions: async (securityId) => (await read<{ items: SecurityVersionSummary[] }>('GET', `/registry/securities/${id(securityId)}/versions`)).items,
    getSecurityVersion: (securityId, version) => read<SecurityVersion>('GET', `/registry/securities/${id(securityId)}/versions/${version}`),
};
