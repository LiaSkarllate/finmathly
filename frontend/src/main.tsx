import '@fontsource/ibm-plex-sans/400.css';
import '@fontsource/ibm-plex-sans/500.css';
import '@fontsource/ibm-plex-sans/600.css';
import '@fontsource/ibm-plex-mono/400.css';
import '@fontsource/ibm-plex-mono/600.css';
import './styles/tokens.css';
import './styles/base.css';
import './styles/components.css';
import './styles/screens.css';

import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { RouterProvider } from 'react-router-dom';

import { router } from './App';
import { PreferencesProvider } from './preferences/Preferences';
import { SessionProvider } from './session/Session';

createRoot(document.getElementById('root')!).render(
    <StrictMode>
        <PreferencesProvider>
            <SessionProvider>
                <RouterProvider router={router} future={{ v7_startTransition: true }} />
            </SessionProvider>
        </PreferencesProvider>
    </StrictMode>,
);
