import { ErrorResponse, InMemoryWebStorage, UserManager, WebStorageStateStore, type User } from 'oidc-client-ts';

import { config } from '../config';
import type { Language } from '../text/language';
import { TIMEOUT_REQUEST } from '../timing';

export const PERMISSIONS = ['registry:read', 'registry:write', 'calculation:read'] as const;

export type Permission = (typeof PERMISSIONS)[number];

export interface Session {
    user: string;
    permissions: Permission[];
}

export type Completion =
    | { kind: 'signed-in'; session: Session; after?: string }
    | { kind: 'no-session'; after?: string }
    | { kind: 'failed'; reason: 'refused' | 'unreachable' };

interface Entry {
    after?: string;
    silent: boolean;
}

const SIGNED_OUT = 'fm-signed-out';
const CLICKED = 'fm-sign-in-clicked';
const CHANNEL = 'finmathly-session';
const NO_SESSION = ['login_required', 'interaction_required', 'consent_required', 'account_selection_required'];

export class SessionEnded extends Error {}

// A wait on the provider ends as a wait on the API does. The library sets no limit unless asked, and asks for
// the limit of a renewal apart from the others.
const TIMEOUT_SECONDS = TIMEOUT_REQUEST / 1000;

const manager = new UserManager({
    authority: config.oidcAuthority,
    client_id: config.oidcClientId,
    redirect_uri: `${location.origin}/signing-in`,
    post_logout_redirect_uri: `${location.origin}/`,
    response_type: 'code',
    scope: ['openid', 'profile', ...PERMISSIONS].join(' '),
    userStore: new WebStorageStateStore({ store: new InMemoryWebStorage() }),
    stateStore: new WebStorageStateStore({ store: sessionStorage }),
    automaticSilentRenew: false,
    revokeTokensOnSignout: true,
    requestTimeoutInSeconds: TIMEOUT_SECONDS,
});

const channel = typeof BroadcastChannel === 'undefined' ? null : new BroadcastChannel(CHANNEL);
const endedListeners = new Set<() => void>();
let ended = false;
let announced = false;
let starting: Promise<void> | null = null;
let completing: Promise<Completion> | null = null;
let renewing: Promise<User | null> | null = null;

const consume = (key: string): boolean => {
    try {
        const was = sessionStorage.getItem(key) !== null;
        sessionStorage.removeItem(key);
        return was;
    } catch {
        return false;
    }
};

export const justSignedOut = consume(SIGNED_OUT);
export const opensOnReturn = location.pathname.startsWith('/signing-in');
export const returnsFromClick = consume(CLICKED) && opensOnReturn;
export const opensWithCheck = !justSignedOut && !opensOnReturn;

const toSession = (user: User): Session => {
    const granted = user.scope?.split(' ') ?? [];
    return {
        user: user.profile.preferred_username ?? user.profile.name ?? user.profile.sub,
        permissions: PERMISSIONS.filter((permission) => granted.includes(permission)),
    };
};

const endSession = (): void => {
    if (ended) return;
    ended = true;
    void manager.removeUser();
};

const announceEnd = (): void => {
    if (announced) return;
    announced = true;
    endedListeners.forEach((listener) => listener());
};

export function expire(): never {
    endSession();
    announceEnd();
    throw new SessionEnded();
}

channel?.addEventListener('message', ({ data }) => {
    if (data !== 'signed-out') return;
    endSession();
});

export const onSignedIn = (listener: (session: Session) => void): (() => void) => manager.events.addUserLoaded((user) => listener(toSession(user)));

export function onEnded(listener: () => void): () => void {
    endedListeners.add(listener);
    return () => {
        endedListeners.delete(listener);
    };
}

export type SignInStart = 'click' | 'check' | 'link';

export function startSignIn(language: Language, after: string | undefined, start: SignInStart): Promise<void> {
    if (start === 'click') {
        try {
            sessionStorage.setItem(CLICKED, '1');
        } catch {}
    }
    const silent = start === 'check';
    starting ??= manager
        .signinRedirect({ ui_locales: language, prompt: silent ? 'none' : undefined, redirectMethod: start === 'link' ? 'replace' : 'assign', state: { after, silent } satisfies Entry })
        .catch((error: unknown) => {
            starting = null;
            throw error;
        });
    return starting;
}

export function completeSignIn(): Promise<Completion> {
    completing ??= manager.signinCallback().then(
        (user): Completion => {
            if (!user) return { kind: 'failed', reason: 'refused' };
            return { kind: 'signed-in', session: toSession(user), after: (user.state as Entry | undefined)?.after };
        },
        (error: unknown): Completion => {
            if (!(error instanceof ErrorResponse)) return { kind: 'failed', reason: 'unreachable' };
            const entry = error.state as Entry | undefined;
            return entry?.silent && NO_SESSION.includes(error.error ?? '') ? { kind: 'no-session', after: entry.after } : { kind: 'failed', reason: 'refused' };
        },
    );
    return completing;
}

export async function accessToken(): Promise<string> {
    if (ended) expire();
    const user = await manager.getUser();
    return user && !user.expired ? user.access_token : renewAccessToken();
}

// The provider takes a refresh token once, so no two renewals may run at the same time.
const renew = (): Promise<User | null> =>
    (renewing ??= manager.signinSilent({ silentRequestTimeoutInSeconds: TIMEOUT_SECONDS }).finally(() => {
        renewing = null;
    }));

manager.events.addAccessTokenExpiring(() => {
    if (!ended) void renew().catch(() => undefined);
});

// The session ends only when the refresh token is gone or the provider refuses it (README 3.10.6). A renewal that got
// no answer keeps the tokens, so the call fails as any call that got no answer, and the next one tries to renew again.
export async function renewAccessToken(): Promise<string> {
    if (ended) expire();
    if (!(await manager.getUser())?.refresh_token) expire();
    let user: User | null;
    try {
        user = await renew();
    } catch (error) {
        if (error instanceof ErrorResponse) expire();
        throw error;
    }
    return user ? user.access_token : expire();
}

export async function signOut(): Promise<void> {
    try {
        sessionStorage.setItem(SIGNED_OUT, '1');
    } catch {}
    channel?.postMessage('signed-out');
    try {
        await manager.signoutRedirect();
    } catch (error) {
        try {
            sessionStorage.removeItem(SIGNED_OUT);
        } catch {}
        throw error;
    }
}
