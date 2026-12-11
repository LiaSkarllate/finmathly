// The settings of the local environment (README 3.6). The frontend and the
// API share one address there, because the dev server, or the local web
// server, forwards the calls of the API to the two services. Every other
// environment serves a file of its own in place of this one (README 3.5.6).
window.config = {
    VITE_FINMATHLY_APP_API_URL: 'http://localhost:3000',
    VITE_FINMATHLY_APP_OIDC_AUTHORITY: 'http://localhost:8090/realms/finmathly',
    VITE_FINMATHLY_APP_OIDC_CLIENT_ID: 'finmathly-frontend'
};
