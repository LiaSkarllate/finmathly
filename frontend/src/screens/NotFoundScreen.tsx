import { Link } from 'react-router-dom';

import { Layout } from '../components/Layout';
import { usePreferences } from '../preferences/Preferences';
import { useSession } from '../session/Session';
import { NOT_FOUND, TEXT } from '../text/common';
import type { Pair } from '../text/language';

export type RecordKind = 'security' | 'modality' | 'index';

const KINDS: Record<RecordKind, { text: Pair; list: Pair; to: string }> = {
    security: { text: NOT_FOUND.security, list: NOT_FOUND.securities, to: '/securities' },
    modality: { text: NOT_FOUND.modality, list: NOT_FOUND.modalities, to: '/modalities' },
    index: { text: NOT_FOUND.index, list: NOT_FOUND.indexes, to: '/indexes' },
};

export function NotFoundScreen({ kind }: { kind?: RecordKind }) {
    const { t } = usePreferences();
    const { session, home } = useSession();
    const record = kind && KINDS[kind];
    return (
        <Layout title={TEXT.notFound} path={[TEXT.notFound]}>
            <p className="text">
                {record ? (
                    <>
                        {t(record.text)}
                        <Link to={record.to}>{t(record.list)}</Link>.
                    </>
                ) : (
                    <>
                        {t(TEXT.notFoundText)}
                        <Link to={session ? home : '/'}>{t(TEXT.home)}</Link>.
                    </>
                )}
            </p>
        </Layout>
    );
}
