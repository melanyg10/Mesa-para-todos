import { ApiError, getCsrfToken, readApiError } from './api.js';

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: { Accept: 'application/json', ...options.headers }
    });
    if (!response.ok) {
        throw new ApiError(await readApiError(response, 'No fue posible actualizar el perfil.'), response.status);
    }
    return response.json();
}

export const getMyProfile = () => request('/api/perfil');

export async function updateMyProfile(profile) {
    const csrf = await getCsrfToken();
    return request('/api/perfil', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
        body: JSON.stringify(profile)
    });
}
