export async function getCsrfToken() {
    const response = await fetch('/api/auth/csrf', {
        headers: { Accept: 'application/json' }
    });
    if (!response.ok) throw new Error('No se pudo preparar la sesión segura. Intenta de nuevo.');
    const token = await response.json();
    if (!token.token || !token.headerName) {
        throw new Error('El servidor no devolvió un token de seguridad válido.');
    }
    return { token: token.token, headerName: token.headerName };
}

export async function readApiError(response, fallback) {
    const data = await response.json().catch(() => ({}));
    if (Array.isArray(data.detalles) && data.detalles.length > 0) {
        return `${data.error || fallback}: ${data.detalles.join('. ')}`;
    }
    return data.error || data.message || fallback;
}

export class ApiError extends Error {
    constructor(message, status) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
    }
}
