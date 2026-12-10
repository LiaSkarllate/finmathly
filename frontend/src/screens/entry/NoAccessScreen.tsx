import { Link, Navigate } from 'react-router-dom';

import { Layout } from '../../components/Layout';
import { Note } from '../../components/Note';
import { usePreferences } from '../../preferences/Preferences';
import { useSession, type Permission } from '../../session/Session';
import { TEXT } from '../../text/common';
import { NO_ACCESS, NO_ACCESS_REASON } from '../../text/entry';

export function NoAccessScreen({ needs }: { needs?: Permission }) {
    const { t } = usePreferences();
    const { session, home } = useSession();
    const nothing = !session?.permissions.length;
    if (!needs && !nothing) return <Navigate to={home} replace />;
    return (
        <Layout heading={needs ? t(NO_ACCESS.title) : t(TEXT.product)} path={[NO_ACCESS.title]}>
            <Note>{t(NO_ACCESS_REASON[needs && !nothing ? needs : 'none'])}</Note>
            {needs && !nothing && (
                <p className="after-note">
                    <Link to={home}>{t(NO_ACCESS.home)}</Link>
                </p>
            )}
        </Layout>
    );
}
