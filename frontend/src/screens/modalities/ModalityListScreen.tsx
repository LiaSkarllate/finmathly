import { useCallback } from 'react';
import { Link } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import type { ModalitySummary } from '../../api/types';
import { BothWidths } from '../../components/BothWidths';
import { Layout } from '../../components/Layout';
import { RecordList, WhenCell, type Column } from '../../components/RecordList';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { CATEGORY, COLUMNS, TEXT } from '../../text/common';
import { MODALITY, noModalityCode } from '../../text/modalities';

const COLUMN_LIST: Column[] = [
    { header: COLUMNS.code, kind: 'code' },
    { header: COLUMNS.name, kind: 'text' },
    { header: TEXT.category, kind: 'enum', tip: 'category', samples: Object.values(CATEGORY) },
    { header: COLUMNS.lastUpdated, kind: 'when' },
];

export function ModalityListScreen() {
    const { t } = usePreferences();
    const { can } = useSession();
    const fetch = useCallback((search: string, after: string | null, limit: number) => registryServiceApi.listModalities({ search, after, limit }), []);
    return (
        <Layout
            title={TEXT.modalities}
            path={[TEXT.modalities]}
            actions={
                can('registry:write') && (
                    <Link className="btn primary" to="/modalities/new">
                        <BothWidths text={MODALITY.register} />
                    </Link>
                )
            }
        >
            <RecordList<ModalitySummary>
                title={TEXT.modalities}
                feminine
                columns={COLUMN_LIST}
                fetch={fetch}
                rowPath={(item) => `/modalities/${item.id}`}
                cells={(item) => (
                    <>
                        <td role="cell">{item.name}</td>
                        <td role="cell">{t(CATEGORY[item.category])}</td>
                        <WhenCell at={item.updatedAt} by={item.updatedBy} />
                    </>
                )}
                empty={(search) => (search ? noModalityCode(search) : TEXT.noModalityYet)}
            />
        </Layout>
    );
}
