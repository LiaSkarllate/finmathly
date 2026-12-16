import { readFileSync } from 'node:fs';

import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

const version = process.env.FINMATHLY_VERSION ?? JSON.parse(readFileSync(new URL('./package.json', import.meta.url), 'utf8')).version;

export default defineConfig({
    plugins: [react()],
    define: { __APP_VERSION__: JSON.stringify(version) },
    server: { port: 3000 },
});
