import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';

import { usePreferences } from '../preferences/Preferences';
import { onEnded, onSignedIn, opensWithCheck, returnsFromClick, signOut as endSessionWithProvider, startSignIn, type Permission, type Session } from './auth';

export type { Permission, Session } from './auth';

interface SessionState {
    session: Session | null;
    ended: boolean;
    checking: boolean;
    pending: 'sign-in' | 'sign-out' | null;
    settle(): void;
    can(permission: Permission): boolean;
    home: string;
    signIn(after?: string): Promise<void>;
    check(after: string | undefined, silent: boolean): Promise<void>;
    signOut(): Promise<void>;
}

const SessionContext = createContext<SessionState | null>(null);

export const homeOf = (session: Session | null): string =>
    session?.permissions.includes('calculation:read') ? '/prices' : session?.permissions.includes('registry:read') ? '/securities' : '/no-access';

const usable = (session: Session): Session =>
    session.permissions.includes('registry:read') ? session : { ...session, permissions: session.permissions.filter((permission) => permission !== 'registry:write') };

export function SessionProvider({ children }: { children: ReactNode }) {
    const { language } = usePreferences();
    const [session, setSession] = useState<Session | null>(null);
    const [ended, setEnded] = useState(false);
    const [checking, setChecking] = useState(opensWithCheck);
    const [pending, setPending] = useState<'sign-in' | 'sign-out' | null>(returnsFromClick ? 'sign-in' : null);
    const settle = useCallback(() => setPending(null), []);

    useEffect(() => {
        // The library also announces the user after each renewal, and the permissions are read once, at the sign-in.
        const offSignedIn = onSignedIn((signed) => setSession((now) => now ?? usable(signed)));
        const offEnded = onEnded(() => setEnded(true));
        return () => {
            offSignedIn();
            offEnded();
        };
    }, []);

    const signIn = useCallback(
        (after?: string) => {
            setPending('sign-in');
            return startSignIn(language, after, 'click').catch((error: unknown) => {
                setPending(null);
                throw error;
            });
        },
        [language],
    );

    const signOut = useCallback(() => {
        setPending('sign-out');
        return endSessionWithProvider().catch((error: unknown) => {
            setPending(null);
            throw error;
        });
    }, []);

    const check = useCallback(
        (after: string | undefined, silent: boolean) =>
            startSignIn(language, after, silent ? 'check' : 'link').catch((error: unknown) => {
                setChecking(false);
                throw error;
            }),
        [language],
    );

    const value = useMemo<SessionState>(() => {
        const can = (permission: Permission) => !!session?.permissions.includes(permission);
        return { session, ended, checking, pending, settle, can, home: homeOf(session), signIn, check, signOut };
    }, [session, ended, checking, pending, settle, signIn, check, signOut]);

    return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
}

export function useSession(): SessionState {
    const state = useContext(SessionContext);
    if (!state) throw new Error('useSession needs a SessionProvider');
    return state;
}
