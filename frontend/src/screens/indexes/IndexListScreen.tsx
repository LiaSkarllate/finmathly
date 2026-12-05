import { useCallback } from 'react';
import { Link } from 'react-router-dom';

import { registryServiceApi } from '../../api';
import type { IndexSummary } from '../../api/types';
import { BothWidths } from '../../components/BothWidths';
import { Layout } from '../../components/Layout';
import { RecordList, WhenCell, type Column } from '../../components/RecordList';
import { formatDate, formatMonth } from '../../format/format';
import { usePreferences } from '../../preferences/Preferences';
import { useSession } from '../../session/Session';
import { COLUMNS, TEXT, VALUE_TYPE } from '../../text/common';
import { INDEX_LIST, LABEL, noIndexCode } from '../../text/indexes';

const COLUMN_LIST: Column[] = [
    { header: COLUMNS.code, kind: 'code' },
    { header: COLUMNS.name, kind: 'text' },
    { header: LABEL.valueType, kind: 'enum', tip: 'valuetype', samples: Object.values(VALUE_TYPE) },
    { header: INDEX_LIST.latestReferenceDate, kind: 'date', tip: 'ref' },
    { header: COLUMNS.lastChanged, kind: 'when' },
];

export function IndexListScreen() {
    const { t, language } = usePreferences();
    const { can } = useSession();
    const fetch = useCallback((search: string, after: string | null, limit: number) => registryServiceApi.listIndexes({ search, after, limit }), []);
    return (
        <Layout
            title={TEXT.indexes}
            path={[TEXT.indexes]}
            actions={
                can('registry:write') && (
                    <Link className="btn primary" to="/indexes/new">
                        <BothWidths text={INDEX_LIST.register} />
                    </Link>
                )
            }
        >
            <RecordList<IndexSummary>
                title={TEXT.indexes}
                columns={COLUMN_LIST}
                fetch={fetch}
                rowPath={(item) => `/indexes/${item.id}`}
                cells={(item) => (
                    <>
                        <td role="cell">{item.name}</td>
                        <td role="cell">{t(VALUE_TYPE[item.valueType])}</td>
                        <td role="cell">
                            {item.latestReferenceDate ? (
                                <span className="num">
                                    {item.valueType === 'MONTHLY_INDEX_NUMBER' ? formatMonth(item.latestReferenceDate, language) : formatDate(item.latestReferenceDate, language)}
                                </span>
                            ) : (
                                <span className="muted">{t(INDEX_LIST.noValues)}</span>
                            )}
                        </td>
                        <WhenCell at={item.updatedAt} by={item.updatedBy} />
                    </>
                )}
                empty={(search) => (search ? noIndexCode(search) : TEXT.noIndexYet)}
            />
        </Layout>
    );
}
