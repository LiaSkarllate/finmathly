import type { components } from './generated/openapi';

type Schemas = components['schemas'];

export type Category = Schemas['Category'];
export type IndexFactorApplication = Schemas['IndexFactorApplication'];
export type ContractualRateDayCountConvention = Schemas['ContractualRateDayCountConvention'];
export type MarketRateDayCountConvention = Schemas['MarketRateDayCountConvention'];
export type DayCountConvention = ContractualRateDayCountConvention;
export type CutRule = Schemas['CutRule'];
export type EventType = Schemas['EventType'];
export type AmortizationBase = Schemas['AmortizationBase'];
export type IndexValueType = Schemas['IndexValueType'];

export type ModalityRules = Schemas['ModalityRules'];
export type ModalityInput = Schemas['ModalityInput'];
export type Modality = Schemas['Modality'];
export type ModalitySummary = Schemas['ModalitySummary'];

export type IndexInput = Schemas['IndexInput'];
export type Index = Schemas['Index'];
export type IndexSummary = Schemas['IndexSummary'];
export type IndexValue = Schemas['IndexValue'];
export type IndexValueVersion = Schemas['IndexValueVersion'];

export type SecurityEvent = Schemas['Event'];
export type SecurityInput = Schemas['SecurityInput'];
export type Security = Schemas['Security'];
export type SecuritySummary = Schemas['SecuritySummary'];
export type SecurityVersionSummary = Schemas['SecurityVersionSummary'];
export type SecurityVersion = Schemas['SecurityVersion'];
export type SecuritySnapshot = Schemas['SecuritySnapshot'];

export type CalculableSecurity = Schemas['CalculableSecurity'];
export type Payment = Schemas['Payment'];
export type ParUnitPriceComponents = Schemas['ParUnitPriceComponents'];
export type PriceResult = Schemas['PriceResult'];

export interface Page<T> {
    items: T[];
    next: string | null;
}

export interface Problem {
    type: string;
    title?: string;
    status: number;
    [value: string]: unknown;
}

export type CallFailure =
    | { kind: 'problem'; problem: Problem }
    | { kind: 'server' }
    | { kind: 'failed' }
    | { kind: 'timeout' }
    | { kind: 'ended' };

export interface RegistryServiceApi {
    listModalities(query: { search?: string; after?: string | null; limit?: number }): Promise<Page<ModalitySummary>>;
    createModality(input: ModalityInput): Promise<Modality>;
    getModality(id: string): Promise<Modality>;
    replaceModality(id: string, input: ModalityInput, readVersion: number): Promise<Modality>;
    deleteModality(id: string): Promise<void>;

    listIndexes(query: { search?: string; after?: string | null; limit?: number }): Promise<Page<IndexSummary>>;
    createIndex(input: IndexInput): Promise<Index>;
    getIndex(id: string): Promise<Index>;
    replaceIndex(id: string, input: IndexInput, readVersion: number): Promise<Index>;
    deleteIndex(id: string): Promise<void>;

    listIndexValues(indexId: string, query: { referenceDate?: string; before?: string | null; limit?: number }): Promise<Page<IndexValue>>;
    getIndexValue(indexId: string, referenceDate: string): Promise<IndexValue>;
    putIndexValue(indexId: string, referenceDate: string, value: string, readVersion: number | null): Promise<{ created: boolean; value: IndexValue }>;
    listIndexValueVersions(indexId: string, referenceDate: string): Promise<IndexValueVersion[]>;

    listSecurities(query: { search?: string; modalityId?: string; indexId?: string; after?: string | null; limit?: number }): Promise<Page<SecuritySummary>>;
    createSecurity(input: SecurityInput): Promise<Security>;
    getSecurity(id: string): Promise<Security>;
    replaceSecurity(id: string, input: SecurityInput, readVersion: number): Promise<Security>;
    listSecurityVersions(id: string): Promise<SecurityVersionSummary[]>;
    getSecurityVersion(id: string, version: number): Promise<SecurityVersion>;
}

export interface CalculationServiceApi {
    listCalculableSecurities(): Promise<CalculableSecurity[]>;
    calculatePrices(securityId: string, calculationDate: string, marketRate: string | null): Promise<PriceResult>;
}
