import FoundationDashboard from './FoundationDashboard.jsx';

// Compradores y fundaciones reservan y gestionan sus propias ofertas con el mismo flujo.
export default function BuyerDashboard({ user, onLogout, onSessionExpired }) {
    return <FoundationDashboard user={user} onLogout={onLogout} onSessionExpired={onSessionExpired} accountType="COMPRADOR" />;
}
