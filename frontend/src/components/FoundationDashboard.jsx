import { useCallback, useEffect, useMemo, useState } from 'react';
import { cancelReservation, getMyReservations, markReservationReceived } from '../services/foundationService.js';
import { getAvailableOffers, reserveOffer } from '../services/offerService.js';
import { coordinatesFor, distanceInKm, formatDateTime, formatPrice } from '../utils/formatters.js';
import { ApiError } from '../services/api.js';
import OfferMap from './OfferMap.jsx';
import { categoryBadgeClass, categoryName } from '../utils/categories.js';
import EmptyState from './EmptyState.jsx';
import { reservationStatusLabel } from '../utils/reservationStatus.js';

export default function FoundationDashboard({ user, onLogout, onSessionExpired, onOpenProfile, accountType = 'FUNDACION' }) {
    const isBuyer = accountType === 'COMPRADOR';
    const [tab, setTab] = useState('resumen');
    const [offers, setOffers] = useState([]);
    const [reservations, setReservations] = useState([]);
    const [search, setSearch] = useState('');
    const [category, setCategory] = useState('TODAS');
    const [loading, setLoading] = useState(true);
    const [busyId, setBusyId] = useState(null);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');
    const [reservationConfirmation, setReservationConfirmation] = useState(null);
    const [selectedOfferId, setSelectedOfferId] = useState(null);
    const [userLocation, setUserLocation] = useState(null);
    const [locationError, setLocationError] = useState('');

    const refresh = useCallback(async () => {
        setLoading(true); setError('');
        try {
            const [offerData, reservationData] = await Promise.all([getAvailableOffers(), getMyReservations()]);
            setOffers(offerData);
            setReservations(reservationData);
        } catch (requestError) {
            if (requestError instanceof ApiError && requestError.status === 401) {
                onSessionExpired?.();
                return;
            }
            setError(requestError.message || 'No fue posible cargar el panel.');
        } finally { setLoading(false); }
    }, [onSessionExpired]);

    useEffect(() => { refresh(); }, [refresh]);

    const categories = useMemo(() => [...new Set(offers.map((offer) => offer.categoria).filter(Boolean))], [offers]);
    const visibleOffers = useMemo(() => offers.filter((offer) => {
        const matchesText = `${offer.productoNombre} ${offer.restauranteNombre} ${offer.direccion}`.toLowerCase().includes(search.toLowerCase());
        const matchesCategory = category === 'TODAS' || offer.categoria === category;
        return matchesText && matchesCategory;
    }).sort((first, second) => {
        if (!userLocation) return 0;
        const firstDistance = distanceInKm(userLocation, first) ?? Number.POSITIVE_INFINITY;
        const secondDistance = distanceInKm(userLocation, second) ?? Number.POSITIVE_INFINITY;
        return firstDistance - secondDistance;
    }), [offers, search, category, userLocation]);
    const confirmedReservations = reservations.filter((reservation) => ['CONFIRMADA', 'ENTREGADA'].includes(reservation.estado));
    const locatedOfferCount = visibleOffers.filter((offer) => coordinatesFor(offer)).length;

    function handleUseLocation() {
        setLocationError('');
        if (!navigator.geolocation) {
            setLocationError('Este navegador no permite consultar tu ubicación.');
            return;
        }

        navigator.geolocation.getCurrentPosition(
            ({ coords }) => {
                setSelectedOfferId(null);
                setUserLocation([coords.latitude, coords.longitude]);
            },
            (geoError) => setLocationError(
                geoError.code === geoError.PERMISSION_DENIED
                    ? 'No se autorizó la ubicación. Puedes seguir explorando el mapa manualmente.'
                    : 'No pudimos obtener tu ubicación. Puedes seguir explorando el mapa manualmente.'
            ),
            { enableHighAccuracy: false, maximumAge: 60000, timeout: 10000 }
        );
    }

    async function handleReserve(event, offer) {
        event.preventDefault();
        const form = event.currentTarget;
        const quantity = Number(new FormData(form).get('cantidad'));
        if (!Number.isInteger(quantity) || quantity < 1 || quantity > Number(offer.cantidadDisponible)) {
            setError(`Indica una cantidad entre 1 y ${offer.cantidadDisponible}.`); return;
        }
        setBusyId(`offer-${offer.ofertaId}`); setError(''); setMessage('');
        try {
            const reservation = await reserveOffer(offer.ofertaId, quantity);
            setReservationConfirmation(reservation);
            setMessage('Tu reserva quedó confirmada. Revisa los datos de recogida:');
            form.reset(); await refresh();
        } catch (requestError) {
            if (requestError instanceof ApiError && requestError.status === 401) onSessionExpired?.();
            else setError(requestError.message || 'No fue posible realizar la reserva.');
        }
        finally { setBusyId(null); }
    }

    async function handleCancel(reservationId) {
        setBusyId(`reservation-${reservationId}`); setError(''); setMessage('');
        try {
            await cancelReservation(reservationId);
            setMessage(`La reserva #${reservationId} fue cancelada.`); await refresh();
        } catch (requestError) {
            if (requestError instanceof ApiError && requestError.status === 401) onSessionExpired?.();
            else setError(requestError.message || 'No fue posible cancelar la reserva.');
        }
        finally { setBusyId(null); }
    }

    async function handleReceive(reservationId) {
        setBusyId(`reservation-${reservationId}`); setError(''); setMessage('');
        try {
            await markReservationReceived(reservationId);
            setMessage(`La reserva #${reservationId} quedó marcada como recibida.`);
            await refresh();
        } catch (requestError) {
            if (requestError instanceof ApiError && requestError.status === 401) onSessionExpired?.();
            else setError(requestError.message || 'No fue posible confirmar la recepción.');
        } finally { setBusyId(null); }
    }

    const panelName = isBuyer ? 'comprador' : 'fundación';

    return <div className={`restaurant-app foundation-app${isBuyer ? ' buyer-app' : ''}`}>
        <header className="restaurant-topbar">
            <a className="brand" href="#panel"><span className="brand-mark">m</span><span className="brand-name">mesa<span>para todos</span></span></a>
            <div className="restaurant-account"><span>Panel de {panelName}</span><strong>{user.nombre}</strong><button className="text-button" type="button" onClick={onOpenProfile}>Mi perfil</button><button className="text-button" type="button" onClick={onLogout}>Salir</button></div>
        </header>
        <div className="restaurant-layout">
            <aside className="restaurant-sidebar">
                <p className="eyebrow">{isBuyer ? 'COMPRADOR' : 'FUNDACIÓN'}</p>
                {[['resumen', '▦', 'Resumen'], ['ofertas', '⌕', isBuyer ? 'Ver ofertas' : 'Explorar ofertas'], ['reservas', '◎', 'Mis reservas']].map(([id, icon, label]) =>
                    <button key={id} className={`restaurant-nav-item${tab === id ? ' active' : ''}`} type="button" onClick={() => setTab(id)}><span>{icon}</span>{label}</button>)}
                <div className="sidebar-hint"><span>✳</span><strong>{isBuyer ? 'Aprovecha algo bueno.' : 'Alimentos que llegan más lejos.'}</strong><small>{isBuyer ? 'Encuentra alimentos disponibles y coordina una recogida cerca de ti.' : 'Encuentra ofertas, reserva lo que necesitan y coordina la recogida.'}</small></div>
            </aside>
            <main className="restaurant-main" id="panel">
                <div className="restaurant-heading"><div><p className="eyebrow">{isBuyer ? 'ESPACIO DEL COMPRADOR' : 'ESPACIO DE LA FUNDACIÓN'}</p><h1>{tab === 'resumen' ? `Hola, ${user.nombre}` : tab === 'ofertas' ? 'Ofertas disponibles' : isBuyer ? 'Mis compras y reservas' : 'Mis reservas'}</h1><p>{isBuyer ? 'Descubre alimentos disponibles, reserva y organiza cuándo recogerlos.' : 'Encuentra alimentos para apoyar a tu comunidad y organiza tus recogidas.'}</p></div><button className="refresh-button" type="button" onClick={refresh} disabled={loading}>↻ {loading ? 'Actualizando' : 'Actualizar'}</button></div>
                {error && <div className="restaurant-alert error" role="alert">{error}</div>}
                {message && <div className="restaurant-alert" role="status">{message}</div>}
                {reservationConfirmation && <ReservationConfirmation reservation={reservationConfirmation} onClose={() => setReservationConfirmation(null)} />}
                {tab === 'resumen' && <>
                    <div className="restaurant-stats">
                        <button className="stat-card" type="button" onClick={() => setTab('ofertas')}><span>{isBuyer ? 'Ofertas para ti' : 'Ofertas para explorar'}</span><strong>{offers.length}</strong><small>Ver ofertas disponibles</small><span className="stat-card-arrow" aria-hidden="true">↗</span></button>
                        <button className="stat-card" type="button" onClick={() => setTab('reservas')}><span>Reservas activas</span><strong>{confirmedReservations.length}</strong><small>Por recoger o confirmar recepción</small><span className="stat-card-arrow" aria-hidden="true">↗</span></button>
                        <button className="stat-card" type="button" onClick={() => setTab('ofertas')}><span>Categorías disponibles</span><strong>{categories.length}</strong><small>Explorar categorías</small><span className="stat-card-arrow" aria-hidden="true">↗</span></button>
                    </div>
                    <section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">{isBuyer ? 'BUENO PARA TU MESA' : 'CERCA DE TU COMUNIDAD'}</p><h2>Ofertas recientes</h2><p>Revisa disponibilidad y horarios antes de reservar.</p></div><button className="small-action" type="button" onClick={() => setTab('ofertas')}>{isBuyer ? 'Ver ofertas →' : 'Explorar todas →'}</button></div><OfferGrid offers={offers.slice(0, 3)} onReserve={handleReserve} busyId={busyId} loading={loading} /></section>
                    <section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">SEGUIMIENTO</p><h2>Seguimiento de reservas</h2></div><button className="small-action" type="button" onClick={() => setTab('reservas')}>Ver reservas →</button></div><ReservationList reservations={reservations.filter((reservation) => ['CONFIRMADA', 'ENTREGADA'].includes(reservation.estado)).slice(0, 3)} offers={offers} busyId={busyId} onCancel={handleCancel} onReceive={handleReceive} onExplore={() => setTab('ofertas')} /></section>
                </>}
                {tab === 'ofertas' && <section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">RESCATA ALIMENTOS</p><h2>Explora lo disponible</h2><p>Busca por producto, restaurante o dirección y revisa el horario de recogida.</p></div></div><div className="foundation-filters"><label>Buscar<input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Ej. pan, restaurante…" /></label><label>Categoría<select value={category} onChange={(event) => setCategory(event.target.value)}><option value="TODAS">Todas las categorías</option>{categories.map((item) => <option key={item} value={item}>{CATEGORY_NAMES[item] || item}</option>)}</select></label></div><section className="offers-map-panel" aria-label="Mapa de ofertas disponibles"><div className="offers-map-heading"><div><p className="eyebrow">MAPA DE OFERTAS</p><h3>Encuentra alimentos cerca</h3><p>{userLocation ? 'Ofertas ordenadas por cercanía a tu ubicación.' : 'Explora las ofertas disponibles por ubicación.'}</p></div><button className="refresh-button" type="button" onClick={handleUseLocation}>⌖ {userLocation ? 'Actualizar ubicación' : 'Usar mi ubicación'}</button></div>{locationError && <p className="location-error" role="status">{locationError}</p>}<OfferMap offers={visibleOffers} selectedOfferId={selectedOfferId} onSelect={setSelectedOfferId} userLocation={userLocation} /><p className="offers-map-caption">{locatedOfferCount} de {visibleOffers.length} ofertas tienen ubicación en el mapa.{userLocation ? ' La distancia se calcula en este navegador.' : ' Puedes explorar el mapa sin compartir tu ubicación.'}</p></section><OfferGrid offers={visibleOffers} onReserve={handleReserve} busyId={busyId} loading={loading} onSelect={setSelectedOfferId} selectedOfferId={selectedOfferId} userLocation={userLocation} hasFilters={Boolean(search || category !== 'TODAS')} onClearFilters={() => { setSearch(''); setCategory('TODAS'); }} /></section>}
                {tab === 'reservas' && <section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">TUS ALIMENTOS RESERVADOS</p><h2>Historial de reservas</h2><p>Consulta los detalles, cancela si tus planes cambian y confirma cuando recibas tu pedido.</p></div></div><ReservationList reservations={reservations} offers={offers} busyId={busyId} onCancel={handleCancel} onReceive={handleReceive} onExplore={() => setTab('ofertas')} /></section>}
            </main>
        </div>
    </div>;
}

function OfferGrid({ offers, onReserve, busyId, loading, onSelect, selectedOfferId, userLocation, hasFilters = false, onClearFilters }) {
    if (loading) return <div className="empty-dashboard"><span className="loader" /> Cargando ofertas…</div>;
    if (!offers.length) return <EmptyState
        icon={hasFilters ? '⌕' : '🥗'}
        title={hasFilters ? 'No hay ofertas con esos filtros' : 'Aún no hay ofertas disponibles'}
        description={hasFilters ? 'Prueba otra búsqueda o categoría para encontrar alimentos cerca.' : 'Cuando un restaurante publique alimentos, aparecerán aquí para que puedas reservarlos.'}
        actionLabel={hasFilters ? 'Limpiar filtros' : undefined}
        onAction={onClearFilters}
    />;
    return <div className="foundation-offer-grid">{offers.map((offer) => {
        const distance = distanceInKm(userLocation, offer);
        const isSelected = String(offer.ofertaId) === String(selectedOfferId);
        return <article className={`foundation-offer-card${isSelected ? ' is-selected' : ''}`} key={offer.ofertaId}>
        <div className="foundation-offer-top"><span className="foundation-food-icon">🥗</span><span className={categoryBadgeClass(offer.categoria)}>{categoryName(offer.categoria)}</span></div>
        <h3>{offer.productoNombre}</h3><p className="foundation-restaurant-name">{offer.restauranteNombre}</p>
        {onSelect && <button className="foundation-map-select" type="button" aria-pressed={isSelected} onClick={() => onSelect(offer.ofertaId)}>⌖ {isSelected ? 'Seleccionada en el mapa' : 'Ver en el mapa'}</button>}
        <div className="foundation-offer-data"><span>Disponibles<strong>{offer.cantidadDisponible} {offer.unidad}</strong></span><span>Precio<strong>{formatPrice(offer.precioUnitario)}</strong></span></div>
        {userLocation && <p className="foundation-distance">{distance == null ? 'Ubicación no disponible' : `A ${distance.toFixed(1)} km de ti`}</p>}
        <p className="foundation-address">⌖ {offer.direccion || 'Dirección no disponible'}</p>
        <p className="foundation-pickup">Recogida: {formatDateTime(offer.recogidaDesde)} – {formatDateTime(offer.recogidaHasta)}</p>
        <form className="foundation-reserve-form" onSubmit={(event) => onReserve(event, offer)}><label>Cantidad<input name="cantidad" type="number" min="1" max={offer.cantidadDisponible} defaultValue="1" required /></label><button className="reserve-button" type="submit" disabled={busyId === `offer-${offer.ofertaId}`}>{busyId === `offer-${offer.ofertaId}` ? 'Reservando…' : 'Reservar'}</button></form>
    </article>;
    })}</div>;
}

function ReservationList({ reservations, offers, busyId, onCancel, onReceive, onExplore }) {
    const offerNames = Object.fromEntries(offers.map((offer) => [offer.ofertaId, offer.productoNombre]));
    if (!reservations.length) return <EmptyState
        icon="◎"
        title="Todavía no tienes reservas"
        description="Explora las ofertas disponibles y reserva alimentos para recogerlos en el restaurante. Tus reservas aparecerán aquí."
        actionLabel="Explorar ofertas"
        onAction={onExplore}
    />;
    return <div className="table-wrap"><table className="dashboard-table"><thead><tr><th>Reserva</th><th>Producto y recogida</th><th>Cantidad</th><th>Total</th><th>Estado</th><th>Creada</th><th>Acción</th></tr></thead><tbody>{reservations.map((reservation) => <tr key={reservation.reservaId}><td>#{reservation.reservaId}</td><td><strong>{reservation.productoNombre || offerNames[reservation.ofertaId] || `Oferta #${reservation.ofertaId}`}</strong><small>{reservation.restauranteNombre || ''} · {reservation.direccion || 'Dirección no disponible'}</small><small>{formatDateTime(reservation.recogidaDesde)} – {formatDateTime(reservation.recogidaHasta)}</small>{reservation.telefonoRestaurante && <small>Tel. <a href={`tel:${reservation.telefonoRestaurante}`}>{reservation.telefonoRestaurante}</a></small>}</td><td>{reservation.cantidad} {reservation.unidad || ''}</td><td>{formatPrice(reservation.precioTotal)}</td><td><span className={`status-pill ${reservation.estado?.toLowerCase()}`}>{reservationStatusLabel(reservation.estado)}</span></td><td>{formatDateTime(reservation.creadaEn)}</td><td>{reservation.estado === 'CONFIRMADA' ? <button className="small-action danger" type="button" disabled={busyId === `reservation-${reservation.reservaId}`} onClick={() => onCancel(reservation.reservaId)}>Cancelar</button> : reservation.estado === 'ENTREGADA' ? <button className="small-action" type="button" disabled={busyId === `reservation-${reservation.reservaId}`} onClick={() => onReceive(reservation.reservaId)}>Confirmar recibida</button> : '—'}</td></tr>)}</tbody></table></div>;
}

function ReservationConfirmation({ reservation, onClose }) {
    return <section className="reservation-confirmation" role="status" aria-live="polite">
        <button className="reservation-confirmation-close" type="button" onClick={onClose} aria-label="Cerrar confirmación">×</button>
        <p className="eyebrow">RESERVA CONFIRMADA</p>
        <h2>Reserva #{reservation.reservaId}</h2>
        <p className="reservation-confirmation-title">{reservation.productoNombre} · {reservation.restauranteNombre}</p>
        <div className="reservation-confirmation-grid">
            <span>Cantidad<strong>{reservation.cantidad} {reservation.unidad || ''}</strong></span>
            <span>Total a pagar en el restaurante<strong>{formatPrice(reservation.precioTotal)}</strong></span>
            <span>Dirección<strong>{reservation.direccion || 'No disponible'}</strong></span>
            <span>Horario de recogida<strong>{formatDateTime(reservation.recogidaDesde)} – {formatDateTime(reservation.recogidaHasta)}</strong></span>
        </div>
        {reservation.telefonoRestaurante && <a className="reservation-contact" href={`tel:${reservation.telefonoRestaurante}`}>Contactar restaurante · {reservation.telefonoRestaurante}</a>}
    </section>;
}
