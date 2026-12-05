const read = (key: string): string => {
    const value = window.config?.[key];
    if (value === undefined || value === '') throw new Error(`public/config.js does not set ${key}`);
    return String(value);
};

export const config = {
    apiUrl: read('VITE_FINMATHLY_APP_API_URL').replace(/\/+$/, ''),
    oidcAuthority: read('VITE_FINMATHLY_APP_OIDC_AUTHORITY'),
    oidcClientId: read('VITE_FINMATHLY_APP_OIDC_CLIENT_ID'),
};
