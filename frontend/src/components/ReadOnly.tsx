import type { ReactNode } from 'react';

import type { TipKey } from '../text/tips';
import { WithTip } from './ConceptTip';

export interface ReadOnlyItem {
    label: string;
    value: ReactNode;
    tip?: TipKey;
    was?: string;
    note?: boolean;
}

export const ReadOnly = ({ items, className = 'ro' }: { items: ReadOnlyItem[]; className?: string }) => (
    <dl className={className}>
        {items.map((item) => (
            <div key={item.label}>
                <dt className={item.note ? 'sr' : undefined}>
                    <WithTip text={item.label} tip={item.tip} />
                </dt>
                {item.note ? (
                    <dd className="note">
                        {item.value}
                        {item.was && <div className="was">{item.was}</div>}
                    </dd>
                ) : (
                    <dd>
                        <span className="val">{item.value}</span>
                        {item.was && <div className="was">{item.was}</div>}
                    </dd>
                )}
            </div>
        ))}
    </dl>
);

export const ReadOnlyValue = ({ label, tip, value, mono = false, srLabel = false }: { label: string; tip?: TipKey; value: string; mono?: boolean; srLabel?: boolean }) => (
    <dl className="ro">
        <div>
            <dt className={srLabel ? 'sr' : undefined}>
                <WithTip text={label} tip={tip} />
            </dt>
            <dd>
                <span className={mono ? 'val mono' : 'val'}>{value}</span>
            </dd>
        </div>
    </dl>
);
