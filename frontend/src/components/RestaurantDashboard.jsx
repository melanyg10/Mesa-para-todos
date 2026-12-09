import { useCallback, useEffect, useMemo, useState } from 'react';
import {
    createOffer, createProduct, deleteProduct, getMyOffers, getProducts,
    getRestaurantReservations, getMyRestaurantProfile, markReservationDelivered,
    publishOffer, updateRestaurantAddress, withdrawOffer
} from '../services/restaurantService.js';
import { formatDateTime, formatPrice } from '../utils/formatters.js';
import { ApiError } from '../services/api.js';
import { categoryBadgeClass, categoryName } from '../utils/categories.js';
import EmptyState from './EmptyState.jsx';
import { reservationStatusLabel } from '../utils/reservationStatus.js';

const CATEGORIES = [
    ['FRUTAS_VERDURAS', 'Frutas y verduras'], ['PANADERIA', 'Panadería'], ['LACTEOS', 'Lácteos'],
    ['CARNES', 'Carnes'], ['COMIDA_PREPARADA', 'Comida preparada'], ['BEBIDAS', 'Bebidas'], ['OTROS', 'Otros']
];

export default function RestaurantDashboard({ user, onLogout, onSessionExpired, onOpenProfile }) {
    const [tab, setTab] = useState('resumen');
    const [offers, setOffers] = useState([]);
    const [products, setProducts] = useState([]);
    const [reservations, setReservations] = useState([]);
    const [restaurant, setRestaurant] = useState(null);
    const [loading, setLoading] = useState(true);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState('');
    const [error, setError] = useState('');

    const refresh = useCallback(async () => {
        setLoading(true);
        setError('');
        try {
            const [offerData, productData, reservationData, restaurantData] = await Promise.all([
                getMyOffers(), getProducts(), getRestaurantReservations(), getMyRestaurantProfile()
            ]);
            setOffers(offerData);
            setProducts(productData);
            setReservations(reservationData);
            setRestaurant(restaurantData);
        } catch (requestError) {
            if (requestError instanceof ApiError && requestError.status === 401) {
                onSessionExpired?.();
                return;
            }
            setError(requestError.message || 'No fue posible cargar el panel.');
        } finally { setLoading(false); }
    }, [onSessionExpired]);

    useEffect(() => { refresh(); }, [refresh]);

    const counts = useMemo(() => ({
        published: offers.filter((offer) => offer.estado === 'PUBLICADA').length,
        reservations: reservations.filter((reservation) => ['CONFIRMADA', 'ENTREGADA'].includes(reservation.estado)).length,
        available: offers
            .filter((offer) => offer.estado === 'PUBLICADA')
            .reduce((sum, offer) => sum + Number(offer.cantidadDisponible || 0), 0)
    }), [offers, reservations]);

    async function perform(action, successMessage) {
        setBusy(true); setError(''); setMessage('');
        try { await action(); setMessage(successMessage); await refresh(); }
        catch (actionError) {
            if (actionError instanceof ApiError && actionError.status === 401) onSessionExpired?.();
            else setError(actionError.message || 'No fue posible completar la acción.');
        }
        finally { setBusy(false); }
    }

    async function submitProduct(event) {
        event.preventDefault(); const form = event.currentTarget; const data = new FormData(form);
        await perform(async () => {
            await createProduct({ nombre: data.get('nombre'), categoria: data.get('categoria'), descripcion: data.get('descripcion') || null });
            form.reset();
        }, 'Producto agregado al catálogo.');
    }

    async function submitOffer(event) {
        event.preventDefault(); const form = event.currentTarget; const data = new FormData(form);
        const venceEn = data.get('venceEn');
        const recogidaDesde = data.get('recogidaDesde');
        const recogidaHasta = data.get('recogidaHasta');
        const fechaVencimiento = form.elements.venceEn;
        const fechaRecogidaDesde = form.elements.recogidaDesde;
        const fechaRecogidaHasta = form.elements.recogidaHasta;
        [fechaVencimiento, fechaRecogidaDesde, fechaRecogidaHasta]
            .forEach((input) => input.setCustomValidity(''));

        const ahoraBogota = new Intl.DateTimeFormat('sv-SE', {
            timeZone: 'America/Bogota', year: 'numeric', month: '2-digit', day: '2-digit',
            hour: '2-digit', minute: '2-digit', hourCycle: 'h23'
        }).format(new Date()).replace(' ', 'T');
        if (venceEn <= ahoraBogota) {
            fechaVencimiento.setCustomValidity('El vencimiento debe ser posterior a la fecha y hora actuales.');
        } else if (recogidaDesde >= recogidaHasta) {
            fechaRecogidaHasta.setCustomValidity('La recogida hasta debe ser posterior a recogida desde.');
        } else if (recogidaHasta > venceEn) {
            fechaRecogidaHasta.setCustomValidity('La recogida debe terminar antes o al mismo tiempo que el vencimiento.');
        } else if (recogidaHasta <= ahoraBogota) {
            fechaRecogidaHasta.setCustomValidity('La fecha final de recogida debe ser futura.');
        }
        if (!form.reportValidity()) return;

        const payload = {
            productoId: Number(data.get('productoId')), cantidadInicial: Number(data.get('cantidadInicial')),
            unidad: data.get('unidad'), precioUnitario: Number(data.get('precioUnitario')),
            venceEn, recogidaDesde, recogidaHasta
        };
        await perform(async () => {
            const offer = await createOffer(payload);
            if (data.get('publicar') === 'on') await publishOffer(offer.ofertaId);
            form.reset();
        }, 'Oferta creada correctamente.');
    }

    async function submitAddress(event) {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        await perform(
            () => updateRestaurantAddress(data.get('direccion')),
            'Dirección actualizada y ubicación del mapa corregida.'
        );
    }

    function goToOfferForm() {
        setTab('resumen');
        window.setTimeout(() => document.getElementById('crear-oferta')?.scrollIntoView({ behavior: 'smooth', block: 'start' }), 0);
    }

    return <div className="restaurant-app">
        <header className="restaurant-topbar">
            <a className="brand" href="#panel"><span className="brand-mark">m</span><span className="brand-name">mesa<span>para todos</span></span></a>
            <div className="restaurant-account"><span>Panel de restaurante</span><strong>{user.nombre}</strong><button className="text-button" type="button" onClick={onOpenProfile}>Mi perfil</button><button className="text-button" type="button" onClick={onLogout}>Salir</button></div>
        </header>
        <div className="restaurant-layout">
            <aside className="restaurant-sidebar">
                <p className="eyebrow">GESTIÓN</p>
                {[['resumen', '▦', 'Resumen'], ['ofertas', '◈', 'Mis ofertas'], ['reservas', '◎', 'Reservas'], ['productos', '＋', 'Productos'], ['direccion', '⌖', 'Dirección']].map(([id, icon, label]) =>
                    <button key={id} className={`restaurant-nav-item${tab === id ? ' active' : ''}`} onClick={() => setTab(id)}><span>{icon}</span>{label}</button>)}
                <div className="sidebar-hint"><span>✳</span><strong>Rescatar también es crecer.</strong><small>Publica alimentos disponibles y dales una nueva oportunidad.</small></div>
            </aside>
            <main className="restaurant-main" id="panel">
                <div className="restaurant-heading"><div><p className="eyebrow">ESPACIO DEL RESTAURANTE</p><h1>{tab === 'resumen' ? `Hola, ${user.nombre}` : ({ ofertas: 'Mis ofertas', reservas: 'Reservas recibidas', productos: 'Catálogo de productos', direccion: 'Dirección del restaurante' }[tab])}</h1><p>Administra tus alimentos y coordina su recogida desde un solo lugar.</p></div><button className="refresh-button" onClick={refresh} disabled={loading}>↻ {loading ? 'Actualizando' : 'Actualizar'}</button></div>
                {error && <div className="restaurant-alert error" role="alert">{error}</div>}{message && <div className="restaurant-alert" role="status">{message}</div>}
                {tab === 'resumen' && <>
                    <div className="restaurant-stats">
                        <button className="stat-card" type="button" onClick={() => setTab('ofertas')}><span>Ofertas publicadas</span><strong>{counts.published}</strong><small>Ver mis ofertas</small><span className="stat-card-arrow" aria-hidden="true">↗</span></button>
                        <button className="stat-card" type="button" onClick={() => setTab('reservas')}><span>Reservas activas</span><strong>{counts.reservations}</strong><small>Coordinar entregas y recibos</small><span className="stat-card-arrow" aria-hidden="true">↗</span></button>
                        <button className="stat-card" type="button" onClick={() => setTab('ofertas')}><span>Porciones disponibles</span><strong>{counts.available}</strong><small>Revisar inventario</small><span className="stat-card-arrow" aria-hidden="true">↗</span></button>
                    </div>
                    <section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">ACTIVIDAD RECIENTE</p><h2>Ofertas de tu restaurante</h2></div><button className="small-action" onClick={() => setTab('ofertas')}>Ver todas →</button></div><OfferList offers={offers.slice(0, 4)} busy={busy} onPublish={(id) => perform(() => publishOffer(id), 'Oferta publicada.')} onWithdraw={(id) => perform(() => withdrawOffer(id), 'Oferta retirada.')} onCreateOffer={goToOfferForm} /></section>
                    <section className="dashboard-card" id="crear-oferta"><div className="dashboard-card-heading"><div><p className="eyebrow">PARA EMPEZAR</p><h2>Publica una nueva oferta</h2><p>Completa los datos del alimento y define cuándo pueden recogerlo.</p></div></div><OfferForm products={products} onSubmit={submitOffer} busy={busy} onNewProduct={() => setTab('productos')} /></section>
                </>}
                {tab === 'ofertas' && <section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">INVENTARIO PUBLICADO</p><h2>Tus ofertas</h2></div></div><OfferList offers={offers} busy={busy} onPublish={(id) => perform(() => publishOffer(id), 'Oferta publicada.')} onWithdraw={(id) => perform(() => withdrawOffer(id), 'Oferta retirada.')} onCreateOffer={goToOfferForm} /></section>}
                {tab === 'reservas' && <section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">COORDINA LA RECOGIDA</p><h2>Reservas de tus ofertas</h2><p>Marca una reserva como entregada cuando el cliente la recoja. Luego podrá confirmar que la recibió.</p></div></div><ReservationList reservations={reservations} offers={offers} busy={busy} onDeliver={(id) => perform(() => markReservationDelivered(id), 'Reserva marcada como entregada.')} onCreateOffer={goToOfferForm} /></section>}
                {tab === 'productos' && <><section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">CATÁLOGO</p><h2>Productos disponibles</h2><p>Los productos asociados a ofertas no se pueden eliminar.</p></div></div>{products.length ? <div className="product-grid">{products.map((product) => <article className="product-card" key={product.id}><span>🥬</span><div><strong>{product.nombre}</strong><small>{CATEGORIES.find(([value]) => value === product.categoria)?.[1] || product.categoria}</small></div><button type="button" className="small-action danger" disabled={busy} onClick={() => {
                    if (window.confirm(`¿Eliminar “${product.nombre}” del catálogo?`)) {
                        perform(() => deleteProduct(product.id), 'Producto eliminado del catálogo.');
                    }
                }}>Eliminar</button></article>)}</div> : <p className="empty-dashboard">Todavía no hay productos en el catálogo.</p>}</section><section className="dashboard-card"><div className="dashboard-card-heading"><div><p className="eyebrow">AGREGAR AL CATÁLOGO</p><h2>Crear producto</h2><p>Después podrás seleccionarlo al publicar una oferta.</p></div></div><ProductForm onSubmit={submitProduct} busy={busy} /></section></>}
                {tab === 'direccion' && <section className="dashboard-card address-card"><div className="dashboard-card-heading"><div><p className="eyebrow">UBICACIÓN DEL NEGOCIO</p><h2>Corrige la dirección del restaurante</h2><p>Escribe una dirección completa para actualizar el marcador de tus ofertas.</p></div></div>{restaurant ? <><div className="current-address"><span>⌖</span><div><small>Dirección actual</small><strong>{restaurant.direccion}</strong></div></div><AddressForm key={restaurant.direccion} currentAddress={restaurant.direccion} onSubmit={submitAddress} busy={busy} /></> : <p className="empty-dashboard">Cargando los datos del restaurante…</p>}</section>}
            </main>
        </div>
    </div>;
}

function OfferForm({ products, onSubmit, busy, onNewProduct }) {
    const initialTime = (hours) => { const date = new Date(Date.now() + hours * 3600000); date.setMinutes(date.getMinutes() - date.getTimezoneOffset()); return date.toISOString().slice(0, 16); };
    const cierreRecogida = initialTime(4);
    return <form className="dashboard-form" onSubmit={onSubmit}><label>Producto<select name="productoId" required defaultValue=""><option value="" disabled>Selecciona un producto</option>{products.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}</select></label><button type="button" className="inline-link" onClick={onNewProduct}>+ Crear producto</button><label>Cantidad<input name="cantidadInicial" type="number" min="1" required placeholder="Ej. 8" /></label><label>Unidad<input name="unidad" required placeholder="porciones, kg, unidades…" /></label><label>Precio por unidad<input name="precioUnitario" type="number" min="0" step="100" required placeholder="0" /></label><label>Vence el<input name="venceEn" type="datetime-local" defaultValue={cierreRecogida} required /></label><label>Recogida desde<input name="recogidaDesde" type="datetime-local" defaultValue={initialTime(1)} required /></label><label>Recogida hasta<input name="recogidaHasta" type="datetime-local" defaultValue={cierreRecogida} required /></label><label className="publish-check"><input name="publicar" type="checkbox" defaultChecked /> Publicar inmediatamente al crear</label><button className="primary-link form-submit" disabled={busy || !products.length}>{busy ? 'Guardando…' : 'Crear oferta'}</button>{!products.length && <small className="form-help">Primero agrega al menos un producto al catálogo.</small>}</form>;
}

function ProductForm({ onSubmit, busy }) {
    return <form className="dashboard-form product-form" onSubmit={onSubmit}><label>Nombre<input name="nombre" required maxLength="120" placeholder="Ej. Almuerzo del día" /></label><label>Categoría<select name="categoria" required>{CATEGORIES.map(([value, label]) => <option key={value} value={value}>{label}</option>)}</select></label><label className="full-field">Descripción<textarea name="descripcion" maxLength="500" rows="3" placeholder="Describe brevemente el producto (opcional)" /></label><button className="primary-link form-submit" disabled={busy}>{busy ? 'Guardando…' : 'Agregar producto'}</button></form>;
}

function AddressForm({ currentAddress, onSubmit, busy }) {
    return <form className="dashboard-form address-form" onSubmit={onSubmit}>
        <label className="full-field">Nueva dirección
            <input name="direccion" defaultValue={currentAddress} maxLength="250" required placeholder="Calle, número, barrio, municipio y departamento" />
        </label>
        <label className="publish-check address-consent"><input name="aceptaUsoDireccion" type="checkbox" required /> Autorizo consultar esta dirección para actualizar su ubicación en el mapa.</label>
        <p className="form-help full-field">Incluye ciudad y departamento para que el mapa ubique correctamente el restaurante.</p>
        <button className="primary-link form-submit" disabled={busy}>{busy ? 'Actualizando…' : 'Guardar dirección y corregir mapa'}</button>
    </form>;
}

function OfferList({ offers, busy, onPublish, onWithdraw, onCreateOffer }) {
    if (!offers.length) return <EmptyState
        icon="◈"
        title="Aún no tienes ofertas"
        description="Publica los alimentos disponibles y aquí podrás seguir su estado y las reservas que reciban."
        actionLabel="Crear una oferta"
        onAction={onCreateOffer}
    />;
    return <div className="table-wrap"><table className="dashboard-table"><thead><tr><th>Producto</th><th>Cantidad</th><th>Precio</th><th>Estado</th><th>Vence el</th><th>Recogida hasta</th><th>Acción</th></tr></thead><tbody>{offers.map((offer) => <tr key={offer.ofertaId}><td><strong>{offer.productoNombre}</strong><small><span className={categoryBadgeClass(offer.categoria)}>{categoryName(offer.categoria)}</span></small></td><td>{offer.cantidadDisponible} {offer.unidad}</td><td>{formatPrice(offer.precioUnitario)}</td><td><span className={`status-pill ${offer.estado?.toLowerCase()}`}>{offer.estado}</span></td><td>{formatDateTime(offer.venceEn)}</td><td>{formatDateTime(offer.recogidaHasta)}</td><td>{offer.estado === 'BORRADOR' ? <button className="small-action" disabled={busy} onClick={() => onPublish(offer.ofertaId)}>Publicar</button> : offer.estado === 'PUBLICADA' ? <button className="small-action danger" disabled={busy} onClick={() => onWithdraw(offer.ofertaId)}>Retirar</button> : '—'}</td></tr>)}</tbody></table></div>;
}

function ReservationList({ reservations, offers, busy, onDeliver, onCreateOffer }) {
    const names = Object.fromEntries(offers.map((offer) => [offer.ofertaId, offer.productoNombre]));
    if (!reservations.length) return <EmptyState
        icon="◎"
        title="Aún no recibes reservas"
        description="Cuando una persona reserve una oferta, aquí encontrarás la cantidad, el estado y los datos para coordinar la recogida."
        actionLabel="Crear una oferta"
        onAction={onCreateOffer}
    />;
    return <div className="table-wrap"><table className="dashboard-table"><thead><tr><th>Reserva</th><th>Oferta y recogida</th><th>Cliente</th><th>Cantidad</th><th>Total</th><th>Estado</th><th>Creada</th><th>Acción</th></tr></thead><tbody>{reservations.map((reservation) => <tr key={reservation.reservaId}><td>#{reservation.reservaId}</td><td><strong>{reservation.productoNombre || names[reservation.ofertaId] || `Oferta #${reservation.ofertaId}`}</strong><small>{reservation.direccion || 'Dirección no disponible'}</small><small>{formatDateTime(reservation.recogidaDesde)} – {formatDateTime(reservation.recogidaHasta)}</small></td><td><strong>{reservation.nombreUsuario || `Usuario #${reservation.usuarioId}`}</strong><small>{reservation.correoUsuario || ''}</small></td><td>{reservation.cantidad} {reservation.unidad || ''}</td><td>{formatPrice(reservation.precioTotal)}</td><td><span className={`status-pill ${reservation.estado?.toLowerCase()}`}>{reservationStatusLabel(reservation.estado)}</span></td><td>{asLocalDateTime(reservation.creadaEn)}</td><td>{reservation.estado === 'CONFIRMADA' ? <button className="small-action" disabled={busy} onClick={() => onDeliver(reservation.reservaId)}>Marcar entregada</button> : '—'}</td></tr>)}</tbody></table></div>;
}
