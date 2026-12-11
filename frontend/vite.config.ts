import { readFileSync } from 'node:fs';

import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

const version = process.env.FINMATHLY_VERSION ?? JSON.parse(readFileSync(new URL('./package.json', import.meta.url), 'utf8')).version;

export default defineConfig({
    plugins: [react()],
    define: { __APP_VERSION__: JSON.stringify(version) },
    server: {
        port: 3000,
        // The dev server answers in place of Traefik (README 3.6.7), so it passes each call of the API on to Traefik, which
        // sends it to its service. It keeps the address that the browser called: with the address of Traefik in its place,
        // the service would take a change for a call from another address and refuse it.
        proxy: {
            '/registry/': { target: 'http://localhost', changeOrigin: false },
            '/calculation/': { target: 'http://localhost', changeOrigin: false },
        },
    },
});
