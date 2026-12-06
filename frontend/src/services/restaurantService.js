import { ApiError, getCsrfToken, readApiError } from './api.js';

async function request(url, options = {}) {
    const response = await fetch(url, { ...options, headers: { Accept: 'application/json', ...options.headers } });
    if (!response.ok) throw new ApiError(await readApiError(response, 'No fue posible completar la acción.'), response.status);
    return response.status === 204 ? null : response.json();
}

async function send(url, method, data) {
    const csrf = await getCsrfToken();
    return request(url, {
        method,
        headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
        ...(data ? { body: JSON.stringify(data) } : {})
    });
}

export const getProducts = () => request('/api/productos');
export const getMyOffers = () => request('/api/ofertas/mis-ofertas');
export const getRestaurantReservations = () => request('/api/reservas/restaurante');
export const getMyRestaurantProfile = () => request('/api/restaurantes/mi-perfil');
export const createProduct = (data) => send('/api/productos', 'POST', data);
export const deleteProduct = (id) => send(`/api/productos/${id}`, 'DELETE');
export const createOffer = (data) => send('/api/ofertas', 'POST', data);
export const publishOffer = (id) => send(`/api/ofertas/${id}/publicar`, 'POST');
export const withdrawOffer = (id) => send(`/api/ofertas/${id}/retirar`, 'POST');
export const markReservationDelivered = (id) => send(`/api/reservas/${id}/entregar`, 'POST');
export const updateRestaurantAddress = (direccion) => send('/api/restaurantes/mi-direccion', 'PUT', {
    direccion,
    aceptaUsoDireccion: true
});
