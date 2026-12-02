import { useCallback, useEffect, useMemo, useState } from 'react';
import L from 'leaflet';
import { MapContainer, Marker, Popup, TileLayer, useMap } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import './styles.css';

const API_OFERTAS = '/api/ofertas/disponibles';
const API_RESERVAS = '/api/ofertas';
const MEDELLIN = [6.2442, -75.5812];

function formatPrice(value) {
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

function formatDateTime(value) {
    if (!value) return 'No especificado';
    const parts = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})/.exec(value);
    if (!parts) return 'No especificado';

    // Java entrega LocalDateTime sin zona; se conserva la hora local de Colombia.
    const date = new Date(Date.UTC(
        Number(parts[1]),
        Number(parts[2]) - 1,
        Number(parts[3]),
        Number(parts[4]),
        Number(parts[5])
    ));

    return new Intl.DateTimeFormat('es-CO', {
        timeZone: 'UTC',
        weekday: 'short',
        day: 'numeric',
        month: 'short',
        hour: '2-digit',
        minute: '2-digit',
        hour12: true
    }).format(date);
}

function coordinatesFor(offer) {
    if (offer.latitud == null || offer.longitud == null
            || offer.latitud === '' || offer.longitud === '') return null;
    const lat = Number(offer.latitud);
    const lng = Number(offer.longitud);
    if (!Number.isFinite(lat) || !Number.isFinite(lng)) return null;
    if (lat < -90 || lat > 90 || lng < -180 || lng > 180) return null;
    return [lat, lng];
}

function iconFor(offer) {
    const isFree = Number(offer.precioUnitario) === 0;
    return L.divIcon({
        className: 'price-marker-container',
        html: `<span class="price-marker${isFree ? ' is-free' : ''}">${formatPrice(offer.precioUnitario)}</span>`,
        iconSize: [76, 38],
        iconAnchor: [38, 38]
    });
}

function MapViewport({ offers, selectedOfferId }) {
    const map = useMap();
    const locationKey = offers
        .map((offer) => `${offer.ofertaId}:${coordinatesFor(offer)?.join(',') ?? ''}`)
        .join('|');

    useEffect(() => {
        const selected = offers.find(
            (offer) => String(offer.ofertaId) === String(selectedOfferId)
        );
        const selectedCoordinates = selected && coordinatesFor(selected);

        if (selectedCoordinates) {
            map.setView(selectedCoordinates, Math.max(map.getZoom(), 14));
            return;
        }

        const locations = offers.map(coordinatesFor).filter(Boolean);
        if (locations.length > 1) {
            map.fitBounds(L.latLngBounds(locations), { padding: [38, 38], maxZoom: 14 });
        } else if (locations.length === 1) {
            map.setView(locations[0], 14);
        } else {
            map.setView(MEDELLIN, 12);
        }
    }, [map, locationKey, offers, selectedOfferId]);

    return null;
}

function OfferMarker({ offer, onSelect }) {
    const coordinates = coordinatesFor(offer);
    if (!coordinates) return null;

    return (
        <Marker
            position={coordinates}
            icon={iconFor(offer)}
            title={`${offer.productoNombre || 'Oferta'} · ${offer.restauranteNombre || 'Restaurante'}`}
            eventHandlers={{ click: () => onSelect(offer.ofertaId) }}
        >
            <Popup>
                <strong>{offer.productoNombre || 'Oferta de alimentos'}</strong>
                <br />
                {formatPrice(offer.precioUnitario)}
            </Popup>
        </Marker>
    );
}

function DetailItem({ label, value }) {
    return (
        <div className="detail-item">
            <span>{label}</span>
            <strong>{value}</strong>
        </div>
    );
}

function OfferDetails({ offer, onReserve, submitting }) {
    if (!offer) return null;

    const hasStock = Number(offer.cantidadDisponible) > 0;

    return (
        <section className="offer-details" aria-live="polite">
            <p className="detail-kicker">{offer.categoria || 'OFERTA DISPONIBLE'}</p>
            <div className="detail-title-row">
                <h3 className="detail-title">{offer.productoNombre || 'Oferta de alimentos'}</h3>
                <span className="status-pill">{offer.estado || 'PUBLICADA'}</span>
            </div>
            <p className="detail-restaurant">{offer.restauranteNombre || 'Restaurante'}</p>

            <div className="detail-grid">
                <DetailItem
                    label="Precio"
                    value={`${formatPrice(offer.precioUnitario)}${Number(offer.precioUnitario) > 0 ? ` / ${offer.unidad || 'unidad'}` : ''}`}
                />
                <DetailItem
                    label="Disponibles"
                    value={`${offer.cantidadDisponible} ${offer.unidad || ''}`.trim()}
                />
                <DetailItem label="Recogida desde" value={formatDateTime(offer.recogidaDesde)} />
                <DetailItem label="Recogida hasta" value={formatDateTime(offer.recogidaHasta)} />
            </div>

            <p className="detail-address">⌖ &nbsp;{offer.direccion || 'Dirección no disponible'}</p>

            {hasStock && (
                <form className="reservation-form" onSubmit={(event) => onReserve(event, offer)}>
                    <div>
                        <label htmlFor={`buyer-id-${offer.ofertaId}`}>ID de comprador o fundación</label>
                        <input
                            id={`buyer-id-${offer.ofertaId}`}
                            name="usuarioId"
                            type="number"
                            min="1"
                            step="1"
                            placeholder="Ej. 4"
                            required
                        />
                    </div>
                    <div>
                        <label htmlFor={`quantity-${offer.ofertaId}`}>Cantidad</label>
                        <input
                            id={`quantity-${offer.ofertaId}`}
                            name="cantidad"
                            type="number"
                            min="1"
                            max={offer.cantidadDisponible}
                            step="1"
                            defaultValue="1"
                            required
                        />
                    </div>
                    <button className="reserve-button" type="submit" disabled={submitting}>
                        {submitting ? 'Procesando reserva…' : 'Reservar alimento'}
                    </button>
                    <p className="demo-caption">
                        Demostración: el formulario usa un ID. Luego lo conectaremos al inicio de sesión.
                    </p>
                </form>
            )}
        </section>
    );
}

export default function App() {
    const [offers, setOffers] = useState([]);
    const [selectedOfferId, setSelectedOfferId] = useState(null);
    const [loading, setLoading] = useState(true);
    const [loadError, setLoadError] = useState('');
    const [notice, setNotice] = useState(null);
    const [submittingOfferId, setSubmittingOfferId] = useState(null);

    const selectedOffer = useMemo(
        () => offers.find((offer) => String(offer.ofertaId) === String(selectedOfferId)) ?? null,
        [offers, selectedOfferId]
    );

    const loadOffers = useCallback(async ({ keepNotice = false } = {}) => {
        if (!keepNotice) setNotice(null);
        setLoading(true);
        setLoadError('');

        try {
            const response = await fetch(API_OFERTAS, {
                headers: { Accept: 'application/json' }
            });
            if (!response.ok) {
                throw new Error('No se pudieron cargar las ofertas. Intenta actualizar.');
            }

            const data = await response.json();
            if (!Array.isArray(data)) {
                throw new Error('La respuesta de ofertas no tiene el formato esperado.');
            }

            setOffers(data);
            setSelectedOfferId((currentId) =>
                data.some((offer) => String(offer.ofertaId) === String(currentId))
                    ? currentId
                    : null
            );
        } catch (error) {
            setOffers([]);
            setSelectedOfferId(null);
            setLoadError(error.message || 'No fue posible conectar con la aplicación.');
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadOffers();
    }, [loadOffers]);

    async function handleReserve(event, offer) {
        event.preventDefault();
        const form = event.currentTarget;
        const formData = new FormData(form);
        const usuarioId = Number(formData.get('usuarioId'));
        const cantidad = Number(formData.get('cantidad'));
        const disponibles = Number(offer.cantidadDisponible);

        if (!Number.isInteger(usuarioId) || usuarioId <= 0) {
            setNotice({ message: 'Escribe un ID de usuario válido.', isError: true });
            return;
        }
        if (!Number.isInteger(cantidad) || cantidad <= 0 || cantidad > disponibles) {
            setNotice({ message: `La cantidad debe estar entre 1 y ${disponibles}.`, isError: true });
            return;
        }

        setSubmittingOfferId(String(offer.ofertaId));
        setNotice(null);
        try {
            const response = await fetch(
                `${API_RESERVAS}/${encodeURIComponent(offer.ofertaId)}/reservas`,
                {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ usuarioId, cantidad })
                }
            );
            const result = await response.json().catch(() => ({}));
            if (!response.ok) {
                throw new Error(result.message || 'No se pudo completar la reserva. Revisa el ID y la disponibilidad.');
            }

            setNotice({
                message: `Reserva #${result.reservaId} confirmada. Estado: ${result.estado}.`,
                isError: false
            });
            form.reset();
            await loadOffers({ keepNotice: true });
        } catch (error) {
            setNotice({
                message: error.message || 'No fue posible conectar con la aplicación.',
                isError: true
            });
        } finally {
            setSubmittingOfferId(null);
        }
    }

    const countLabel = offers.length === 1
        ? '1 oferta disponible para rescatar'
        : `${offers.length} ofertas disponibles para rescatar`;

    return (
        <>
            <header className="topbar">
                <a className="brand" href="/" aria-label="Mesa para todos, inicio">
                    <span className="brand-mark" aria-hidden="true">m</span>
                    <span className="brand-name">mesa<span>para todos</span></span>
                </a>
                <div className="topbar-caption"><span className="live-dot" /> Alimentos rescatados cerca de ti</div>
                <button className="refresh-button" type="button" onClick={() => loadOffers()} disabled={loading}>
                    <span aria-hidden="true">↻</span> {loading ? 'Cargando' : 'Actualizar'}
                </button>
            </header>

            <main className="page-shell">
                <section className="intro">
                    <div>
                        <p className="eyebrow">BUENO PARA TI, MEJOR PARA TODOS</p>
                        <h1>Encuentra comida cerca.</h1>
                        <p className="intro-copy">Descubre alimentos disponibles y ayuda a que nada se desperdicie.</p>
                    </div>
                    <div className="intro-note"><span aria-hidden="true">✳</span> Cada rescate cuenta</div>
                </section>

                <section className="explorer" aria-label="Explorar ofertas de alimentos">
                    <div className="map-column">
                        <div className="map-heading">
                            <div>
                                <h2>Ofertas en tu zona</h2>
                                <p>{loading ? 'Buscando ofertas disponibles…' : loadError || countLabel}</p>
                            </div>
                            <span className="map-label"><span aria-hidden="true">⌖</span> Medellín y alrededores</span>
                        </div>

                        <MapContainer
                            center={MEDELLIN}
                            zoom={12}
                            scrollWheelZoom={false}
                            className="map-view"
                        >
                            <MapViewport offers={offers} selectedOfferId={selectedOfferId} />
                            <TileLayer
                                url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
                                maxZoom={19}
                                attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors'
                            />
                            {offers.map((offer) => (
                                <OfferMarker
                                    key={offer.ofertaId}
                                    offer={offer}
                                    onSelect={setSelectedOfferId}
                                />
                            ))}
                        </MapContainer>

                        <div className="map-footnote">
                            <span className="legend-dot" /> Oferta disponible
                            <span>Selecciona un marcador para ver sus detalles</span>
                        </div>
                    </div>

                    <aside className="offers-panel" aria-label="Lista y detalles de ofertas">
                        <div className="panel-heading">
                            <div>
                                <p className="eyebrow">DISPONIBLES AHORA</p>
                                <h2>Ofertas <span className="count-badge">{offers.length}</span></h2>
                            </div>
                            <span className="panel-spark" aria-hidden="true">✳</span>
                        </div>

                        {notice && (
                            <div className={`notice${notice.isError ? ' is-error' : ''}`} role="status" aria-live="polite">
                                {notice.message}
                            </div>
                        )}

                        <div className="offer-list" aria-live="polite">
                            {loading && <div className="loading-card"><span className="loader" /> Cargando ofertas…</div>}
                            {!loading && loadError && <div className="loading-card">{loadError}</div>}
                            {!loading && !loadError && offers.map((offer) => (
                                <button
                                    className={`offer-card${String(offer.ofertaId) === String(selectedOfferId) ? ' is-selected' : ''}`}
                                    key={offer.ofertaId}
                                    type="button"
                                    aria-label={`Ver ${offer.productoNombre} en ${offer.restauranteNombre}`}
                                    onClick={() => setSelectedOfferId(offer.ofertaId)}
                                >
                                    <span className="food-thumb" aria-hidden="true">🥗</span>
                                    <span className="offer-card-copy">
                                        <strong>{offer.productoNombre || 'Oferta de alimentos'}</strong>
                                        <span>{offer.restauranteNombre || 'Restaurante'}</span>
                                    </span>
                                    <span className="offer-card-price">{formatPrice(offer.precioUnitario)}</span>
                                </button>
                            ))}
                        </div>

                        {!loading && !loadError && offers.length === 0 && (
                            <div className="empty-state">
                                <span className="empty-icon" aria-hidden="true">♧</span>
                                <h3>Aún no hay ofertas por aquí</h3>
                                <p>Actualiza más tarde para ver nuevos alimentos disponibles.</p>
                            </div>
                        )}

                        <OfferDetails
                            offer={selectedOffer}
                            onReserve={handleReserve}
                            submitting={String(submittingOfferId) === String(selectedOfferId)}
                        />

                        <p className="demo-note">
                            Modo demostración: la reserva solicita un ID de usuario porque todavía no hay inicio de sesión.
                        </p>
                    </aside>
                </section>

                <footer className="page-footer">
                    <span>Mesa para todos · Rescatemos alimentos, juntos.</span>
                    <a href="https://www.openstreetmap.org/fixthemap" target="_blank" rel="noreferrer">
                        Reportar un problema del mapa
                    </a>
                </footer>
            </main>
        </>
    );
}
