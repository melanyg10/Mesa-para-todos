export function formatPrice(value) {
    const price = Number(value);
    if (!Number.isFinite(price)) return 'Precio por consultar';
    if (price === 0) return 'Gratis';
    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        minimumFractionDigits: 0,
        maximumFractionDigits: 2
    }).format(price);
}

export function formatDateTime(value) {
    if (!value) return 'No especificado';
    const parts = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})/.exec(value);
    if (!parts) return 'No especificado';

    // Java entrega LocalDateTime sin zona; se conserva la hora local de Colombia.
    const date = new Date(Date.UTC(
        Number(parts[1]), Number(parts[2]) - 1, Number(parts[3]),
        Number(parts[4]), Number(parts[5])
    ));
    return new Intl.DateTimeFormat('es-CO', {
        timeZone: 'UTC', weekday: 'short', day: 'numeric', month: 'short',
        hour: '2-digit', minute: '2-digit', hour12: true
    }).format(date);
}

export function coordinatesFor(offer) {
    if (offer.latitud == null || offer.longitud == null
            || offer.latitud === '' || offer.longitud === '') return null;
    const lat = Number(offer.latitud);
    const lng = Number(offer.longitud);
    if (!Number.isFinite(lat) || !Number.isFinite(lng)) return null;
    if (lat < -90 || lat > 90 || lng < -180 || lng > 180) return null;
    return [lat, lng];
}

export function distanceInKm(origin, offer) {
    const destination = coordinatesFor(offer);
    if (!origin || !destination) return null;

    const toRadians = (degrees) => degrees * Math.PI / 180;
    const [originLatitude, originLongitude] = origin;
    const [destinationLatitude, destinationLongitude] = destination;
    const latitudeDifference = toRadians(destinationLatitude - originLatitude);
    const longitudeDifference = toRadians(destinationLongitude - originLongitude);
    const haversine = Math.sin(latitudeDifference / 2) ** 2
        + Math.cos(toRadians(originLatitude))
        * Math.cos(toRadians(destinationLatitude))
        * Math.sin(longitudeDifference / 2) ** 2;
    const boundedHaversine = Math.min(1, Math.max(0, haversine));

    const distance = 6371 * 2 * Math.atan2(
        Math.sqrt(boundedHaversine),
        Math.sqrt(1 - boundedHaversine)
    );
    return Math.round(distance * 10) / 10;
}
