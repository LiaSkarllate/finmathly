import { useLayoutEffect, useRef, type ReactNode } from 'react';

import { usePreferences } from '../preferences/Preferences';
import { AUDIT, DECIMAL } from '../text/components';
import type { Pair } from '../text/language';
import type { TipKey } from '../text/tips';
import { ActionButton } from './ActionButton';
import { Waiting } from './Messages';
import { WithTip } from './ConceptTip';

export const Bar = ({ width, inline = false }: { width: string; inline?: boolean }) => <span className={inline ? 'skel inl' : 'skel'} style={{ width }} />;

export function Skeleton({ children }: { children: ReactNode }) {
    const area = useRef<HTMLDivElement>(null);
    useLayoutEffect(() => {
        area.current?.setAttribute('inert', '');
    }, []);
    return (
        <div ref={area} className="skeleton" aria-hidden="true">
            <Waiting />
            {children}
        </div>
    );
}

export function SkeletonButton({ label, waiting, stillWaiting, primary = false }: { label: Pair; waiting: Pair; stillWaiting: Pair; primary?: boolean }) {
    return (
        <Skeleton>
            <ActionButton primary={primary} busy={false} label={label} waiting={waiting} stillWaiting={stillWaiting} />
        </Skeleton>
    );
}

export function SkeletonField({ label, tip, reference = false, note, srLabel = false }: { label: Pair | null; tip?: TipKey; reference?: boolean; note?: Pair; srLabel?: boolean }) {
    const { t } = usePreferences();
    return (
        <div className="field">
            <div className={srLabel ? 'lblrow sr' : 'lblrow'}>
                {label ? (
                    <WithTip text={t(label)} tip={tip} as="label" />
                ) : (
                    <span className="lbl">
                        <Bar width="40%" inline />
                    </span>
                )}
            </div>
            <input tabIndex={-1} readOnly />
            {reference && <div className="ref">{t(DECIMAL)}</div>}
            {note && (
                <div className="note">
                    <span className="txt">{t(note)}</span>
                </div>
            )}
        </div>
    );
}

export function SkeletonPairs({ items }: { items: ([Pair, TipKey?] | null)[] }) {
    const { t } = usePreferences();
    return (
        <dl className="ro grid">
            {items.map((item, k) => (
                <div key={k}>
                    <dt>{item ? <WithTip text={t(item[0])} tip={item[1]} /> : <Bar width="40%" inline />}</dt>
                    <dd>
                        <Bar width="60%" />
                    </dd>
                </div>
            ))}
        </dl>
    );
}

export const AUDIT_ITEMS: [Pair][] = [[AUDIT.createdBy], [AUDIT.createdAt], [AUDIT.lastChangedBy], [AUDIT.lastChangedAt]];
