// The settings of the frontend in the local environment (README 3.6.5). The
// frontend and the API share one address there, as in staging, because
// Traefik sends each call to the frontend or to a service, by its path.
window.config = {
    VITE_FINMATHLY_APP_API_URL: 'http://localhost',
    VITE_FINMATHLY_APP_OIDC_AUTHORITY: 'http://localhost:8090/realms/finmathly',
    VITE_FINMATHLY_APP_OIDC_CLIENT_ID: 'finmathly-frontend'
};
