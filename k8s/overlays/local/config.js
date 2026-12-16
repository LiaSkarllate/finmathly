// The settings of the frontend in the local environment (README 3.6.5). The
// API has a domain of its own there, as in staging and in production.
window.config = {
    VITE_FINMATHLY_APP_API_URL: 'http://api.finmathly.localhost',
    VITE_FINMATHLY_APP_OIDC_AUTHORITY: 'http://localhost:8090/realms/finmathly',
    VITE_FINMATHLY_APP_OIDC_CLIENT_ID: 'finmathly-local-frontend'
};
