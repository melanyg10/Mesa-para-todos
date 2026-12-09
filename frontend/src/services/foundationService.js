import { ApiError, getCsrfToken, readApiError } from './api.js';

export async function getMyReservations() {
    const response = await fetch('/api/reservas/mis-reservas', { headers: { Accept: 'application/json' } });
    if (!response.ok) throw new ApiError(await readApiError(response, 'No se pudieron cargar tus reservas.'), response.status);
    return response.json();
}

export async function cancelReservation(reservationId) {
    const csrf = await getCsrfToken();
    const response = await fetch(`/api/reservas/${encodeURIComponent(reservationId)}/cancelar`, {
        method: 'POST', headers: { Accept: 'application/json', [csrf.headerName]: csrf.token }
    });
    if (!response.ok) throw new ApiError(await readApiError(response, 'No se pudo cancelar la reserva.'), response.status);
    return response.json();
}

export async function markReservationReceived(reservationId) {
    const csrf = await getCsrfToken();
    const response = await fetch(`/api/reservas/${encodeURIComponent(reservationId)}/recibida`, {
        method: 'POST', headers: { Accept: 'application/json', [csrf.headerName]: csrf.token }
    });
    if (!response.ok) throw new ApiError(await readApiError(response, 'No se pudo confirmar la recepción.'), response.status);
    return response.json();
}
