import { usePreferences } from '../preferences/Preferences';
import type { Pair } from '../text/language';

export function BothWidths({ text }: { text: Pair }) {
    const { language } = usePreferences();
    const shown = language === 'pt-BR' ? 1 : 0;
    return (
        <span className="both">
            {text.map((version, k) => (
                <span key={k} aria-hidden={k !== shown || undefined} data-shown={k === shown || undefined}>
                    {version}
                </span>
            ))}
        </span>
    );
}
