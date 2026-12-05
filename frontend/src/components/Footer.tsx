import { usePreferences } from '../preferences/Preferences';
import { TEXT } from '../text/common';

export function Footer() {
    const { t } = usePreferences();
    return (
        <footer className="foot">
            <div>
                <span>{t(TEXT.product)} {__APP_VERSION__}</span>
                <span>{t(TEXT.releasedUnder)}</span>
                <a href="https://github.com/LiaSkarllate/finmathly">{t(TEXT.sourceCode)}</a>
            </div>
        </footer>
    );
}
