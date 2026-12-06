import { ApiError, getCsrfToken, readApiError } from './api.js';

export async function getAvailableOffers() {
    const response = await fetch('/api/ofertas/disponibles', {
        headers: { Accept: 'application/json' }
    });
    if (!response.ok) {
        throw new ApiError('No se pudieron cargar las ofertas. Intenta actualizar.', response.status);
    }
    const data = await response.json();
    if (!Array.isArray(data)) throw new Error('La respuesta de ofertas no tiene el formato esperado.');
    return data;
}

export async function reserveOffer(offerId, cantidad) {
    const csrf = await getCsrfToken();
    const response = await fetch(`/api/ofertas/${encodeURIComponent(offerId)}/reservas`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
        body: JSON.stringify({ cantidad })
    });
    if (!response.ok) {
        throw new ApiError(await readApiError(response, 'No se pudo completar la reserva.'), response.status);
    }
    return response.json();
}
