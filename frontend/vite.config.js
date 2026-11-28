import {defineConfig} from 'vite';
import react from '@vitejs/plugin-react';

const backend = 'http://localhost:8090';

export default defineConfig({
    plugins: [react()],
    server: {
        port: 3000,
        proxy: {
            '/api': backend,
            '/poker': {target: backend, ws: true},
        },
    },
    test: {
        environment: 'jsdom',
        setupFiles: './src/test/setup.js',
    },
});
