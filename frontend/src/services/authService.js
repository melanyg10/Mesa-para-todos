import { ApiError, getCsrfToken, readApiError } from './api.js';

export async function signIn({ correo, contrasena }) {
    const csrf = await getCsrfToken();
    const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
        body: JSON.stringify({ correo, contrasena })
    });
    if (!response.ok) {
        throw new ApiError(await readApiError(response, 'No se pudo iniciar sesión.'), response.status);
    }
    return response.json();
}

export async function createAccount(type, accountData) {
    const endpoints = {
        comprador: '/api/compradores',
        fundacion: '/api/fundaciones',
        restaurante: '/api/restaurantes'
    };
    const endpoint = endpoints[type];
    if (!endpoint) throw new Error('Selecciona un tipo de cuenta válido.');

    const csrf = await getCsrfToken();
    const response = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
        body: JSON.stringify(accountData)
    });
    if (!response.ok) {
        throw new ApiError(await readApiError(response, 'No se pudo crear la cuenta.'), response.status);
    }
    return response.json();
}

export async function signOut() {
    const csrf = await getCsrfToken();
    const response = await fetch('/api/auth/logout', {
        method: 'POST', headers: { [csrf.headerName]: csrf.token }
    });
    if (!response.ok) {
        throw new ApiError(await readApiError(response, 'No se pudo cerrar sesión.'), response.status);
    }
}
