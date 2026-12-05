import { useCallback } from 'react';
import { Link, useSearchParams } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import type { SecuritySummary } from '../../api/types';
import { ComboBox } from '../../components/ComboBox';
import { BothWidths } from '../../components/BothWidths';
import { Layout } from '../../components/Layout';
import { RecordList, WhenCell, type Column } from '../../components/RecordList';
import { formatDate } from '../../format/format';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { COLUMNS, TEXT } from '../../text/common';
import { NOT_LOADED } from '../../text/registry';
import { noSecurityCode, SECURITY_LIST } from '../../text/securities';
import { listed, useIndexes, useModalities } from '../registry';

const COLUMN_LIST: Column[] = [
    { header: COLUMNS.code, kind: 'code' },
    { header: COLUMNS.name, kind: 'text' },
    { header: TEXT.modality, kind: 'code', tip: 'modality' },
    { header: TEXT.maturityDate, kind: 'date', tip: 'maturity' },
    { header: COLUMNS.lastChanged, kind: 'when' },
];

const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

const idFrom = (params: URLSearchParams, key: 'modality' | 'index') => {
    const asked = params.get(key) ?? '';
    return UUID.test(asked) ? asked : '';
};

export function SecurityListScreen() {
    const { t, language } = usePreferences();
    const { can } = useSession();
    const [params, setParams] = useSearchParams();
    const modalityId = idFrom(params, 'modality');
    const indexId = idFrom(params, 'index');
    const modalities = useModalities();
    const indexes = useIndexes();

    const filter = (key: 'modality' | 'index', value: string) => {
        const next = new URLSearchParams(params);
        if (value) next.set(key, value);
        else next.delete(key);
        setParams(next, { replace: true });
    };

    const fetch = useCallback(
        (search: string, after: string | null, limit: number) => registryServiceApi.listSecurities({ search, after, limit, modalityId: modalityId || undefined, indexId: indexId || undefined }),
        [modalityId, indexId],
    );

    return (
        <Layout
            title={TEXT.securities}
            path={[TEXT.securities]}
            actions={
                can('registry:write') && (
                    <Link className="btn primary" to="/securities/new">
                        <BothWidths text={SECURITY_LIST.register} />
                    </Link>
                )
            }
        >
            <RecordList<SecuritySummary>
                title={TEXT.securities}
                columns={COLUMN_LIST}
                fetch={fetch}
                filterKey={`${modalityId}|${indexId}`}
                hold={(!!modalityId && modalities === 'loading') || (!!indexId && indexes === 'loading')}
                filters={
                    <>
                        <ComboBox
                            id="f-mod"
                            label={t(SECURITY_LIST.searchByModality)}
                            options={listed(modalities).map((m) => ({ value: m.id, label: m.code, detail: m.name }))}
                            loading={modalities === 'loading'}
                            value={modalityId}
                            onChange={(value) => filter('modality', value)}
                            clearLabel={t(SECURITY_LIST.clearModality)}
                            emptyNote={t(modalities === 'failed' ? NOT_LOADED.modalities : TEXT.noModalityYet)}
                        />
                        <ComboBox
                            id="f-idx"
                            label={t(SECURITY_LIST.searchByIndex)}
                            options={listed(indexes).map((i) => ({ value: i.id, label: i.code, detail: i.name }))}
                            loading={indexes === 'loading'}
                            value={indexId}
                            onChange={(value) => filter('index', value)}
                            clearLabel={t(SECURITY_LIST.clearIndex)}
                            emptyNote={t(indexes === 'failed' ? NOT_LOADED.indexes : TEXT.noIndexYet)}
                        />
                    </>
                }
                rowPath={(item) => `/securities/${item.id}`}
                cells={(item) => (
                    <>
                        <td role="cell">{item.name}</td>
                        <td role="cell">
                            <span className="mono">{item.modalityCode}</span>
                        </td>
                        <td role="cell">
                            <span className="num">{formatDate(item.maturityDate, language)}</span>
                        </td>
                        <WhenCell at={item.updatedAt} by={item.updatedBy} />
                    </>
                )}
                empty={(search) =>
                    modalityId || indexId ? SECURITY_LIST.noMatch : search ? noSecurityCode(search) : SECURITY_LIST.noneYet
                }
            />
        </Layout>
    );
}
