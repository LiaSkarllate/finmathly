import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';

import { formatDateTime } from '../format/format';
import { usePreferences } from '../preferences/Preferences';
import { useSession } from '../session/Session';
import { AUDIT, STATUS } from '../text/components';
import type { Pair } from '../text/language';
import type { TipKey } from '../text/tips';
import { TipButton } from './ConceptTip';
import { useLocked } from './FormBody';
import { ReadOnly, type ReadOnlyItem } from './ReadOnly';

export function Section({ title, tip, children }: { title: Pair; tip?: TipKey; children: ReactNode }) {
    const { t } = usePreferences();
    return (
        <section className="sec">
            <h2>
                {t(title)}
                {tip && <TipButton tip={tip} name={t(title)} />}
            </h2>
            {children}
        </section>
    );
}

export const ReadOnlyGrid = ({ items }: { items: ReadOnlyItem[] }) => <ReadOnly className="ro grid" items={items} />;

export function Audit({ createdBy, createdAt, updatedBy, updatedAt }: { createdBy: string; createdAt: string; updatedBy: string; updatedAt: string }) {
    const { t, language } = usePreferences();
    const when = (at: string) => {
        const shown = formatDateTime(at, language);
        return <span className="num">{`${shown.date} ${shown.time}`}</span>;
    };
    return (
        <Section title={AUDIT.title}>
            <ReadOnlyGrid
                items={[
                    { label: t(AUDIT.createdBy), value: createdBy },
                    { label: t(AUDIT.createdAt), value: when(createdAt) },
                    { label: t(AUDIT.updatedBy), value: updatedBy },
                    { label: t(AUDIT.updatedAt), value: when(updatedAt) },
                ]}
            />
        </Section>
    );
}

export function StatusNote({ kind, locked, id, hasSecurities = true, skeleton = false }: { kind: 'modality' | 'index'; locked: boolean; id: string; hasSecurities?: boolean; skeleton?: boolean }) {
    const { t } = usePreferences();
    const { can } = useSession();
    const text = STATUS[kind];
    return (
        <div className="status">
            <div className="status-slot">
                <p className="note" data-shown={(skeleton || locked) || undefined} aria-hidden={(!skeleton && !locked) || undefined}>
                    <span className="txt">
                        {t(text.locked)}
                        {can('registry:write') && t(text.action)}{' '}
                    </span>
                    {!skeleton && locked ? hasSecurities && <Link to={`/securities?${kind}=${id}`}>{t(text.link)}</Link> : <span className="txt">{t(text.link)}</span>}
                </p>
                <p className="note" data-shown={(!skeleton && !locked) || undefined} aria-hidden={(skeleton || locked) || undefined}>
                    <span className="txt">{t(can('registry:write') ? text.open : text.unused)}</span>
                </p>
            </div>
        </div>
    );
}

export function Checkbox({ id, label, tip, checked, onChange }: { id: string; label: string; tip?: TipKey; checked: boolean; onChange(checked: boolean): void }) {
    const locked = useLocked();
    return (
        <div className="check">
            <input type="checkbox" id={id} checked={checked} aria-disabled={locked || undefined} onChange={(event) => !locked && onChange(event.target.checked)} />
            <span>
                <label htmlFor={id}>{tip ? label.slice(0, label.lastIndexOf(' ') + 1) : label}{tip && <span className="tipgap">{label.slice(label.lastIndexOf(' ') + 1)}</span>}</label>
                {tip && <TipButton tip={tip} name={label} glued />}
            </span>
        </div>
    );
}

export function focusFirstInvalid(root: HTMLElement | null) {
    requestAnimationFrame(() => {
        const field = root?.querySelector<HTMLInputElement>('.invalid input');
        if (!field) return;
        field.focus({ preventScroll: true });
        field.scrollIntoView({ behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth', block: 'center' });
    });
}
