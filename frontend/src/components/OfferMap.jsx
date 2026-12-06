import { useEffect } from 'react';
import L from 'leaflet';
import { MapContainer, Marker, Popup, TileLayer, useMap } from 'react-leaflet';
import { coordinatesFor, formatPrice } from '../utils/formatters.js';

const MEDELLIN = [6.2442, -75.5812];

function iconFor(offer, selected = false) {
    const isFree = Number(offer.precioUnitario) === 0;
    return L.divIcon({
        className: 'price-marker-container',
        html: `<span class="price-marker${isFree ? ' is-free' : ''}${selected ? ' is-selected' : ''}">${formatPrice(offer.precioUnitario)}</span>`,
        iconSize: [76, 38],
        iconAnchor: [38, 38]
    });
}

function MapViewport({ offers, selectedOfferId, userLocation }) {
    const map = useMap();
    const locationKey = offers
        .map((offer) => `${offer.ofertaId}:${coordinatesFor(offer)?.join(',') ?? ''}`)
        .join('|');

    useEffect(() => {
        const selected = offers.find((offer) => String(offer.ofertaId) === String(selectedOfferId));
        const selectedCoordinates = selected && coordinatesFor(selected);
        if (selectedCoordinates) {
            map.setView(selectedCoordinates, Math.max(map.getZoom(), 14));
            return;
        }
        const locations = offers.map(coordinatesFor).filter(Boolean);
        if (userLocation) {
            map.setView(userLocation, 13);
            return;
        }
        if (locations.length > 1) {
            map.fitBounds(L.latLngBounds(locations), { padding: [38, 38], maxZoom: 14 });
        } else if (locations.length === 1) {
            map.setView(locations[0], 14);
        } else {
            map.setView(MEDELLIN, 12);
        }
    }, [map, locationKey, offers, selectedOfferId, userLocation]);
    return null;
}

function OfferMarker({ offer, onSelect, selected }) {
    const coordinates = coordinatesFor(offer);
    if (!coordinates) return null;
    return (
        <Marker
            position={coordinates}
            icon={iconFor(offer, selected)}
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

function UserLocationMarker({ position }) {
    if (!position) return null;
    return (
        <Marker
            position={position}
            icon={L.divIcon({
                className: 'user-location-marker',
                html: '<span></span>',
                iconSize: [22, 22],
                iconAnchor: [11, 11]
            })}
            title="Tu ubicación"
        >
            <Popup>Tu ubicación</Popup>
        </Marker>
    );
}

export default function OfferMap({ offers, selectedOfferId, onSelect, userLocation = null }) {
    return (
        <MapContainer center={MEDELLIN} zoom={12} scrollWheelZoom={false} className="map-view">
            <MapViewport offers={offers} selectedOfferId={selectedOfferId} userLocation={userLocation} />
            <TileLayer
                url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
                maxZoom={19}
                attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors'
            />
            <UserLocationMarker position={userLocation} />
            {offers.map((offer) => (
                <OfferMarker
                    key={offer.ofertaId}
                    offer={offer}
                    onSelect={onSelect}
                    selected={String(offer.ofertaId) === String(selectedOfferId)}
                />
            ))}
        </MapContainer>
    );
}
