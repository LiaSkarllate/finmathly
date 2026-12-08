import { readFileSync } from 'node:fs';

import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

const version = process.env.FINMATHLY_VERSION ?? JSON.parse(readFileSync(new URL('./package.json', import.meta.url), 'utf8')).version;

export default defineConfig({
    plugins: [react()],
    define: { __APP_VERSION__: JSON.stringify(version) },
    server: {
        port: 3000,
        // The local environment has no Traefik (README 3.6), so the dev server forwards each call of the API to its service, by the path.
        // It keeps the address that the browser called, as the web server of the frontend does: with the address of the
        // service in its place, the service would take a change for a call from another address and refuse it.
        proxy: {
            '/registry/': { target: 'http://localhost:8081', changeOrigin: false },
            '/calculation/': { target: 'http://localhost:8082', changeOrigin: false },
        },
    },
});
