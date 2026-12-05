import { useEffect, useRef } from 'react';

import type { PriceResult } from '../../api/types';
import { Layout } from '../../components/Layout';
import { usePreferences } from '../../preferences/Preferences';
import { returnsFromClick } from '../../session/auth';
import { useSession } from '../../session/Session';
import { useSignIn } from '../../session/useSignIn';
import { ActionButton } from '../../components/ActionButton';
import { TEXT } from '../../text/common';
import { LANDING } from '../../text/entry';
import { ResultPanel } from '../prices/ResultPanel';
import sample from './sample.json';

const SAMPLE = sample as PriceResult;

export function LandingScreen() {
    const { t } = usePreferences();
    const signIn = useSignIn();
    const { pending } = useSession();
    const heading = useRef<HTMLHeadingElement>(null);

    useEffect(() => heading.current?.focus({ preventScroll: true }), []);

    return (
        <Layout heading={null} path={[]}>
            <div className="lp">
                <section className="lp-open">
                    <div>
                        <h1 ref={heading} tabIndex={-1}>
                            {t(LANDING.heading)}
                        </h1>
                        <p className="lead">
                            {t(LANDING.lead)}
                        </p>
                        <ActionButton primary busy={pending === 'sign-in'} resumed={returnsFromClick} label={TEXT.signIn} waiting={TEXT.signingIn} stillWaiting={TEXT.stillSigningIn} onClick={() => pending || signIn()} />
                    </div>
                    <div>
                        <ResultPanel result={SAMPLE} />
                    </div>
                </section>
                <section className="cols">
                    <div>
                        <h2>{t(LANDING.calculates)}</h2>
                        <ul>
                            <li>{t(LANDING.calculatesPar)}</li>
                            <li>{t(LANDING.calculatesUnit)}</li>
                        </ul>
                    </div>
                    <div className="stack">
                        <div>
                            <h2>{t(LANDING.leavesOut)}</h2>
                            <ul>
                                <li>{t(LANDING.leavesOutUnit)}</li>
                            </ul>
                        </div>
                        <div>
                            <h2>{t(LANDING.checkable)}</h2>
                            <ul>
                                <li>{t(LANDING.checkableDetails)}</li>
                                <li>{t(LANDING.checkableVersion)}</li>
                            </ul>
                        </div>
                    </div>
                </section>
            </div>
        </Layout>
    );
}
