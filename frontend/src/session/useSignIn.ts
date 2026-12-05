import { useCallback } from 'react';
import { useLocation } from 'react-router-dom';

import { useMessages } from '../components/Messages';
import { useGuard } from '../components/UnsavedChanges';
import { TEXT } from '../text/common';
import { pick } from '../text/language';
import { useSession } from './Session';

export function useSignIn(): () => void {
    const { signIn } = useSession();
    const { confirmLeave } = useGuard();
    const messages = useMessages();
    const { pathname, search, state } = useLocation();

    return useCallback(async () => {
        const after = (state as { after?: string } | null)?.after ?? (pathname === '/' ? undefined : pathname + search);
        if (!(await confirmLeave())) return;
        signIn(after).catch(() => messages.show({ level: 'error', text: (lang) => pick(lang, TEXT.signInUnreachable) }));
    }, [state, pathname, search, confirmLeave, signIn, messages]);
}
