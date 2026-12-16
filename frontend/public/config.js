// The settings of the frontend under the development server of Vite (README
// 3.6.7), which calls the API of the local environment. Every environment
// serves a file of its own in place of this one (README 3.5.6).
window.config = {
    VITE_FINMATHLY_APP_API_URL: 'http://api.finmathly.localhost',
    VITE_FINMATHLY_APP_OIDC_AUTHORITY: 'http://localhost:8090/realms/finmathly',
    VITE_FINMATHLY_APP_OIDC_CLIENT_ID: 'finmathly-local-frontend'
};
