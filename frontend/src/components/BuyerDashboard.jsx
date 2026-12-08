import FoundationDashboard from './FoundationDashboard.jsx';

// Compradores y fundaciones reservan y gestionan sus propias ofertas con el mismo flujo.
export default function BuyerDashboard({ user, onLogout, onSessionExpired, onOpenProfile }) {
    return <FoundationDashboard user={user} onLogout={onLogout} onSessionExpired={onSessionExpired} onOpenProfile={onOpenProfile} accountType="COMPRADOR" />;
}
