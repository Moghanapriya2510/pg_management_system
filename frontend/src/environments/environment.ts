// Development environment (default; used by `ng serve` / `ng build --configuration development`).
// The backend runs on :8082; CORS on the backend already allows the :4200 dev origin.
export const environment = {
  production: false,
  apiBase: 'http://localhost:8082/api',
  filesBase: 'http://localhost:8082',
  wsBase: 'http://localhost:8082/ws',
};
