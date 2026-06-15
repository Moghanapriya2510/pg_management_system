// Production environment. Assumes the SPA is served same-origin behind a reverse
// proxy that forwards /api and /ws to the backend (so no hardcoded host/port).
export const environment = {
  production: true,
  apiBase: '/api',
  filesBase: '',
  wsBase: '/ws',
};
