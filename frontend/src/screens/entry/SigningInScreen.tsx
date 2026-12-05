import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

import { useMessages } from '../../components/Messages';
import { completeSignIn, returnsFromClick } from '../../session/auth';
import { homeOf, useSession } from '../../session/Session';
import { TEXT } from '../../text/common';
import { pick } from '../../text/language';
import { LandingScreen } from './LandingScreen';

export function SigningInScreen() {
    const navigate = useNavigate();
    const messages = useMessages();
    const { settle } = useSession();

    useEffect(() => {
        let current = true;
        completeSignIn().then((result) => {
            if (!current) return;
            if (result.kind === 'signed-in') return navigate(result.after ?? homeOf(result.session), { replace: true });
            settle();
            if (result.kind === 'no-session') return navigate(result.after ?? '/', { replace: true });
            navigate('/', { replace: true });
            messages.show({ level: 'error', text: (lang) => pick(lang, result.reason === 'refused' ? TEXT.signInRefused : TEXT.signInUnreachable) });
        });
        return () => {
            current = false;
        };
    }, [navigate, messages, settle]);

    useEffect(() => settle, [settle]);

    return returnsFromClick ? <LandingScreen /> : null;
}
