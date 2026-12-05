import { useEffect, useLayoutEffect, useRef, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';

import { usePreferences, useShownTheme, type Theme } from '../preferences/Preferences';
import { TEXT } from '../text/common';
import { LANGUAGE_OPTION } from '../text/components';
import { pick, type Language, type Pair } from '../text/language';
import { returnsFromClick } from '../session/auth';
import { useSession, type Permission } from '../session/Session';
import { useSignIn } from '../session/useSignIn';
import { useMessages } from './Messages';
import { useGuard } from './UnsavedChanges';
import { BothWidths } from './BothWidths';
import { Logo, MenuIcon } from './icons';
import { ActionButton } from './ActionButton';
import { DURATION_EXIT } from '../timing';

function useMarker<T extends HTMLElement>(chosen: string) {
    const { language } = usePreferences();
    const group = useRef<T>(null);
    const marker = useRef<HTMLSpanElement>(null);
    const [placed, setPlaced] = useState(false);
    useLayoutEffect(() => {
        const place = (still = true) => {
            const target = group.current?.querySelector<HTMLElement>('[data-chosen="true"]');
            if (!marker.current) return;
            marker.current.hidden = !target;
            if (!target || !group.current) return;
            const vertical = marker.current.classList.contains('v');
            const box = group.current.getBoundingClientRect();
            const at = target.getBoundingClientRect();
            if (box.width === 0) return;
            const shown = marker.current;
            const transform = vertical ? `translateY(${at.top - box.top + (at.height - 24) / 2}px)` : `translateX(${at.left - box.left + (at.width - 24) / 2}px)`;
            if (shown.style.transform === transform) return;
            if (still) {
                shown.style.transition = 'none';
                requestAnimationFrame(() => requestAnimationFrame(() => (shown.style.transition = '')));
            }
            shown.style.transform = transform;
        };
        place(false);
        const frame = requestAnimationFrame(() => setPlaced(true));
        let width: number | undefined;
        const resized = new ResizeObserver(([entry]) => {
            const before = width;
            width = entry.contentRect.width;
            if (before !== undefined && before !== width) place();
        });
        if (group.current) resized.observe(group.current);
        document.fonts?.ready.then(() => place(false));
        return () => {
            cancelAnimationFrame(frame);
            resized.disconnect();
        };
    }, [chosen, language]);
    return { group, marker, placed };
}

function Selector<T extends string>({ label, options, chosen, onChoose }: {
    label: Pair;
    options: { value: T; text: Pair; name?: string }[];
    chosen: T;
    onChoose(value: T): void;
}) {
    const { t } = usePreferences();
    const { group, marker, placed } = useMarker<HTMLDivElement>(chosen);
    return (
        <div className="sel" role="group" aria-label={t(label)} ref={group}>
            {options.map((option) => (
                <button
                    key={option.value}
                    type="button"
                    aria-pressed={option.value === chosen}
                    aria-label={option.name}
                    data-chosen={option.value === chosen}
                    onClick={() => onChoose(option.value)}
                >
                    <BothWidths text={option.text} />
                </button>
            ))}
            <span ref={marker} className={`mk${placed ? '' : ' still'}`} aria-hidden="true" />
        </div>
    );
}

function Selectors({ labeled = false }: { labeled?: boolean }) {
    const { language, setLanguage, setTheme, t } = usePreferences();
    const theme = useShownTheme();
    return (
        <div className={labeled ? 'msel' : 'sels'}>
            {labeled && <span className="lbl">{t(TEXT.language)}</span>}
            <Selector<Language>
                label={TEXT.language}
                chosen={language}
                onChoose={setLanguage}
                options={[
                    { value: 'pt-BR', text: LANGUAGE_OPTION.portuguese, name: t(LANGUAGE_OPTION.portugueseName) },
                    { value: 'en-US', text: LANGUAGE_OPTION.english, name: t(LANGUAGE_OPTION.englishName) },
                ]}
            />
            {labeled && <span className="lbl">{t(TEXT.theme)}</span>}
            <Selector<Theme>
                label={TEXT.theme}
                chosen={theme}
                onChoose={setTheme}
                options={[
                    { value: 'light', text: TEXT.light },
                    { value: 'dark', text: TEXT.dark },
                ]}
            />
        </div>
    );
}

const NAVIGATION: { to: string; text: Pair; needs: Permission }[] = [
    { to: '/prices', text: TEXT.priceCalculation, needs: 'calculation:read' },
    { to: '/securities', text: TEXT.securities, needs: 'registry:read' },
    { to: '/modalities', text: TEXT.modalities, needs: 'registry:read' },
    { to: '/indexes', text: TEXT.indexes, needs: 'registry:read' },
];

const sectionOf = (path: string) => (/^\/securit/.test(path) ? '/securities' : /^\/modalit/.test(path) ? '/modalities' : /^\/index/.test(path) ? '/indexes' : /^\/prices/.test(path) ? '/prices' : '');

function Navigation({ className, linkClass, vertical = false, hidden }: { className: string; linkClass?: string; vertical?: boolean; hidden?: boolean }) {
    const { t } = usePreferences();
    const { can } = useSession();
    const { pathname } = useLocation();
    const section = sectionOf(pathname);
    const { group, marker, placed } = useMarker<HTMLElement>(section);
    return (
        <nav className={className} ref={group} aria-label={t(TEXT.main)} hidden={hidden}>
            {NAVIGATION.filter((link) => can(link.needs)).map((link) => (
                <Link key={link.to} to={link.to} className={linkClass} aria-current={link.to === section ? 'page' : undefined}>
                    <span data-chosen={link.to === section}>
                        <BothWidths text={link.text} />
                    </span>
                </Link>
            ))}
            <span ref={marker} className={`mk${vertical ? ' v' : ''}${placed ? '' : ' still'}`} aria-hidden="true" />
        </nav>
    );
}

type Folded = 0 | 1 | 2 | 3 | 4;

export function TopBar() {
    const { t, language } = usePreferences();
    const { session, ended, home, signOut, pending } = useSession();
    const signIn = useSignIn();
    const { confirmLeave } = useGuard();
    const messages = useMessages();
    const { pathname } = useLocation();
    const [menuOpen, setMenuOpen] = useState(false);
    const [menuShown, setMenuShown] = useState(false);
    const [menuIn, setMenuIn] = useState(false);
    const [folded, setFolded] = useState<Folded>(0);
    const inner = useRef<HTMLDivElement>(null);
    const end = useRef<HTMLDivElement>(null);
    const menu = useRef<HTMLDivElement>(null);
    const button = useRef<HTMLButtonElement>(null);
    const signedIn = !!session && !ended && pathname !== '/signing-in';
    const hasNavigation = signedIn && NAVIGATION.some((link) => session.permissions.includes(link.needs));

    useEffect(() => {
        if (menuOpen) {
            setMenuShown(true);
            return;
        }
        setMenuIn(false);
        const wait = setTimeout(() => setMenuShown(false), DURATION_EXIT);
        return () => clearTimeout(wait);
    }, [menuOpen]);

    useEffect(() => {
        if (!menuOpen || !menuShown) return;
        const frame = requestAnimationFrame(() => setMenuIn(true));
        return () => cancelAnimationFrame(frame);
    }, [menuOpen, menuShown]);

    useEffect(() => {
        if (!menuOpen) return;
        const onKey = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                setMenuOpen(false);
                button.current?.focus();
            }
        };
        const onClick = (event: MouseEvent) => {
            const target = event.target as Node;
            if (!menu.current?.contains(target) && !button.current?.contains(target)) setMenuOpen(false);
        };
        document.addEventListener('keydown', onKey);
        document.addEventListener('click', onClick);
        return () => {
            document.removeEventListener('keydown', onKey);
            document.removeEventListener('click', onClick);
        };
    }, [menuOpen]);

    useLayoutEffect(() => {
        const fit = () => {
            const bar = inner.current;
            const right = end.current;
            if (!bar || !right) return;
            const groups = [...bar.querySelectorAll<HTMLElement>('[data-fold]')];
            const menuButton = bar.querySelector<HTMLElement>('.menu-btn');
            groups.forEach((group) => (group.hidden = false));
            if (menuButton) menuButton.hidden = true;
            const over = () => {
                const limit = bar.getBoundingClientRect().right - parseFloat(getComputedStyle(bar).paddingRight);
                const used = Math.max(...[...bar.children].filter((child) => !(child as HTMLElement).hidden).map((child) => child.getBoundingClientRect().right));
                return used > limit + 0.5 || right.scrollWidth > right.clientWidth + 0.5;
            };
            let level: Folded = 0;
            for (const step of [1, 2, 3, 4] as const) {
                if (!over()) break;
                bar.querySelectorAll<HTMLElement>(`[data-fold="${step}"]`).forEach((group) => (group.hidden = true));
                if (menuButton) menuButton.hidden = false;
                level = step;
            }
            setFolded(level);
            if (level === 0) setMenuOpen(false);
        };
        fit();
        addEventListener('resize', fit);
        document.fonts?.ready.then(fit);
        return () => removeEventListener('resize', fit);
    }, [language, signedIn, hasNavigation]);

    const leave = async () => {
        if (!(await confirmLeave())) return;
        signOut().catch(() => messages.show({ level: 'error', text: (lang) => pick(lang, TEXT.signOutFailed) }));
    };

    return (
        <header className="bar">
            <div className="bar-in" ref={inner}>
                <Link className="brand" to={signedIn ? home : '/'} aria-label={t(TEXT.product)}>
                    <Logo />
                    <span data-fold="4" hidden={folded >= 4}>
                        {t(TEXT.product)}
                    </span>
                </Link>
                {hasNavigation && (
                    <div data-fold="2" hidden={folded >= 2}>
                        <Navigation className="nav" />
                    </div>
                )}
                <div className="bar-end" ref={end}>
                    <div data-fold="1" hidden={folded >= 1}>
                        <Selectors />
                    </div>
                    <button
                        ref={button}
                        type="button"
                        className="btn icon menu-btn"
                        aria-label={t(TEXT.menu)}
                        aria-controls="phone-menu"
                        aria-expanded={menuOpen}
                        hidden={folded === 0}
                        onClick={() => setMenuOpen((open) => !open)}
                    >
                        <MenuIcon />
                    </button>
                    {signedIn && (
                        <span className="who" data-fold="3" hidden={folded >= 3}>
                            {session.user}
                        </span>
                    )}
                    {signedIn ? (
                        <ActionButton key="sign-out" busy={pending === 'sign-out'} label={TEXT.signOut} waiting={TEXT.signingOut} stillWaiting={TEXT.stillSigningOut} onClick={() => pending || leave()} />
                    ) : (
                        <ActionButton key="sign-in" busy={pending === 'sign-in'} resumed={returnsFromClick} label={TEXT.signIn} waiting={TEXT.signingIn} stillWaiting={TEXT.stillSigningIn} onClick={() => pending || signIn()} />
                    )}
                </div>
            </div>
            <div ref={menu} id="phone-menu" className={`phone-menu${menuIn ? ' in' : ''}`} hidden={!menuShown || folded === 0}>
                {hasNavigation && folded >= 2 && <Navigation className="msec nlinks" linkClass="nl" vertical />}
                {folded >= 1 && (
                    <div className="msec">
                        <Selectors labeled />
                    </div>
                )}
                {signedIn && folded >= 3 && <div className="msec who">{session.user}</div>}
            </div>
        </header>
    );
}
