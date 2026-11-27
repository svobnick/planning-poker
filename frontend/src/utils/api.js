// The backend serves the frontend, so both live on the same host.
// In dev, Vite proxies /api and /poker to the backend (see vite.config.js).
export const API_URL = '/api';
export const WS_URL = `${window.location.protocol === 'https:' ? 'wss' : 'ws'}://${window.location.host}/poker`;
