import { formatDateTime, formatPrice } from '../utils/formatters.js';

function DetailItem({ label, value }) {
    return (
        <div className="detail-item">
            <span>{label}</span>
            <strong>{value}</strong>
        </div>
    );
}

export default function OfferDetails({ offer, onReserve, submitting, user, onLogin, canReserve }) {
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
                <DetailItem label="Disponibles" value={`${offer.cantidadDisponible} ${offer.unidad || ''}`.trim()} />
                <DetailItem label="Recogida desde" value={formatDateTime(offer.recogidaDesde)} />
                <DetailItem label="Recogida hasta" value={formatDateTime(offer.recogidaHasta)} />
            </div>
            <p className="detail-address">⌖ &nbsp;{offer.direccion || 'Dirección no disponible'}</p>
            {hasStock && canReserve && (
                <form className="reservation-form" onSubmit={(event) => onReserve(event, offer)}>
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
                </form>
            )}
            {hasStock && !user && (
                <div className="login-prompt">
                    <p>Ingresa para reservar este alimento.</p>
                    <button className="reserve-button" type="button" onClick={onLogin}>Ingresar para reservar</button>
                </div>
            )}
            {hasStock && user && !canReserve && (
                <div className="login-prompt"><p>Las reservas están disponibles para cuentas de comprador o fundación.</p></div>
            )}
        </section>
    );
}
