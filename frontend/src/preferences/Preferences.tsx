import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';

import { pick, type Language, type Pair } from '../text/language';
import { stored } from './storage';

export type Theme = 'light' | 'dark';

interface Preferences {
    language: Language;
    setLanguage(language: Language): void;
    theme: Theme | null;
    setTheme(theme: Theme): void;
    t(pair: Pair): string;
}

const PreferencesContext = createContext<Preferences | null>(null);

const firstLanguage = (): Language => {
    const kept = stored.get('fm-lang');
    if (kept === 'en-US' || kept === 'pt-BR') return kept;
    return /^pt/i.test(navigator.language || '') ? 'pt-BR' : 'en-US';
};

const firstTheme = (): Theme | null => {
    const kept = stored.get('fm-theme');
    return kept === 'light' || kept === 'dark' ? kept : null;
};

export function PreferencesProvider({ children }: { children: ReactNode }) {
    const [language, setLanguageState] = useState<Language>(firstLanguage);
    const [theme, setThemeState] = useState<Theme | null>(firstTheme);

    useEffect(() => {
        document.documentElement.lang = language;
    }, [language]);

    useEffect(() => {
        if (theme) document.documentElement.dataset.theme = theme;
        else delete document.documentElement.dataset.theme;
    }, [theme]);

    const setLanguage = useCallback((next: Language) => {
        stored.set('fm-lang', next);
        setLanguageState(next);
    }, []);

    const setTheme = useCallback((next: Theme) => {
        stored.set('fm-theme', next);
        setThemeState(next);
    }, []);

    const value = useMemo<Preferences>(
        () => ({ language, setLanguage, theme, setTheme, t: (pair) => pick(language, pair) }),
        [language, setLanguage, theme, setTheme],
    );
    return <PreferencesContext.Provider value={value}>{children}</PreferencesContext.Provider>;
}

export function usePreferences(): Preferences {
    const preferences = useContext(PreferencesContext);
    if (!preferences) throw new Error('usePreferences needs a PreferencesProvider');
    return preferences;
}

export function useShownTheme(): Theme {
    const { theme } = usePreferences();
    const query = '(prefers-color-scheme: dark)';
    const [systemDark, setSystemDark] = useState(() => window.matchMedia(query).matches);
    useEffect(() => {
        const media = window.matchMedia(query);
        const follow = () => setSystemDark(media.matches);
        media.addEventListener('change', follow);
        return () => media.removeEventListener('change', follow);
    }, []);
    return theme ?? (systemDark ? 'dark' : 'light');
}
