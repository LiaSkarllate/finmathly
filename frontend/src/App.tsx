import { useEffect, useRef, type ReactNode } from 'react';
import { createBrowserRouter, Navigate, Outlet, useLocation, useMatches, type RouteObject } from 'react-router-dom';

import './layout/compact';
import { TipsProvider } from './components/ConceptTip';
import { DialogProvider } from './components/Dialog';
import { Footer } from './components/Footer';
import { MessagesProvider, useMessages } from './components/Messages';
import { TopBar } from './components/TopBar';
import { UnsavedChangesGuard } from './components/UnsavedChanges';
import { usePreferences } from './preferences/Preferences';
import { justSignedOut, returnsFromClick } from './session/auth';
import { useSession, type Permission } from './session/Session';
import { TEXT } from './text/common';
import { pick } from './text/language';
import { LandingScreen } from './screens/entry/LandingScreen';
import { NoAccessScreen } from './screens/entry/NoAccessScreen';
import { SigningInScreen } from './screens/entry/SigningInScreen';
import { IndexScreen } from './screens/indexes/IndexScreen';
import { IndexValuesScreen } from './screens/indexes/IndexValuesScreen';
import { IndexListScreen } from './screens/indexes/IndexListScreen';
import { ModalityListScreen } from './screens/modalities/ModalityListScreen';
import { ModalityScreen } from './screens/modalities/ModalityScreen';
import { NotFoundScreen } from './screens/NotFoundScreen';
import { PriceCalculationScreen } from './screens/prices/PriceCalculationScreen';
import { SecurityHistoryScreen } from './screens/securities/SecurityHistoryScreen';
import { SecurityListScreen } from './screens/securities/SecurityListScreen';
import { SecurityScreen } from './screens/securities/SecurityScreen';

function Frame() {
    const { checking, check } = useSession();
    const { pathname, search } = useLocation();
    const unknown = useMatches().some((match) => (match.handle as { unknown?: boolean } | undefined)?.unknown);
    const messages = useMessages();
    const { t } = usePreferences();
    const opened = useRef(false);

    useEffect(() => {
        if (opened.current) return;
        opened.current = true;
        if (justSignedOut) messages.show({ level: 'info', text: (lang) => pick(lang, TEXT.signedOut) });
        if (checking) check(pathname === '/' ? undefined : pathname + search, pathname === '/' || unknown).catch(() => messages.show({ level: 'error', text: (lang) => pick(lang, TEXT.signInUnreachable) }));
    }, [checking, check, pathname, search, unknown, messages]);

    if (checking) return null;
    if (pathname === '/signing-in' && !returnsFromClick) return <Outlet />;
    return (
        <>
            <a
                className="skip"
                href="#main"
                onClick={(event) => {
                    event.preventDefault();
                    document.querySelector<HTMLElement>('#main h1')?.focus();
                }}
            >
                {t(TEXT.skipToContent)}
            </a>
            <TopBar />
            <Outlet />
            <Footer />
        </>
    );
}

function Root() {
    return (
        <MessagesProvider>
            <TipsProvider>
                <DialogProvider>
                    <UnsavedChangesGuard>
                        <Frame />
                    </UnsavedChangesGuard>
                </DialogProvider>
            </TipsProvider>
        </MessagesProvider>
    );
}

function Gate({ needs, children }: { needs?: Permission; children: ReactNode }) {
    const { session, can } = useSession();
    const { pathname, search } = useLocation();
    if (!session) return <Navigate to="/" replace state={{ after: pathname + search }} />;
    if (!session.permissions.length) return <NoAccessScreen />;
    if (needs && !can(needs)) return <NoAccessScreen needs={needs === WRITE && !can(READ) ? READ : needs} />;
    return <>{children}</>;
}

function Home() {
    const { session, home } = useSession();
    return session ? <Navigate to={home} replace /> : <LandingScreen />;
}

const gated = (path: string, element: ReactNode, needs?: Permission): RouteObject => ({ path, element: <Gate needs={needs}>{element}</Gate> });
const READ: Permission = 'registry:read';
const WRITE: Permission = 'registry:write';

export const router = createBrowserRouter(
    [
        {
            element: <Root />,
            children: [
                { path: '/', element: <Home /> },
                { path: '/signing-in', element: <SigningInScreen /> },
                gated('/no-access', <NoAccessScreen />),
                gated('/prices', <PriceCalculationScreen />, 'calculation:read'),
                gated('/securities', <SecurityListScreen />, READ),
                gated('/securities/new', <SecurityScreen key="new" />, WRITE),
                gated('/securities/:id', <SecurityScreen />, READ),
                gated('/securities/:id/versions', <SecurityHistoryScreen />, READ),
                gated('/modalities', <ModalityListScreen />, READ),
                gated('/modalities/new', <ModalityScreen key="new" />, WRITE),
                gated('/modalities/:id', <ModalityScreen />, READ),
                gated('/indexes', <IndexListScreen />, READ),
                gated('/indexes/new', <IndexScreen key="new" />, WRITE),
                gated('/indexes/:id', <IndexScreen />, READ),
                gated('/indexes/:id/values', <IndexValuesScreen />, READ),
                { path: '*', element: <NotFoundScreen />, handle: { unknown: true } },
            ],
        },
    ],
    { future: { v7_relativeSplatPath: true } },
);
