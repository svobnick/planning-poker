// Backend address. Set VITE_API_URL at build time to point somewhere else.
export const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8090';
export const WS_URL = API_URL.replace(/^http/, 'ws') + '/poker';
