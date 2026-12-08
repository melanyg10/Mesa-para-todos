import { useCallback, useEffect, useMemo, useState } from 'react';
import 'leaflet/dist/leaflet.css';
import './styles.css';
import AccountDialog from './components/AccountDialog.jsx';
import OfferDetails from './components/OfferDetails.jsx';
import OfferMap from './components/OfferMap.jsx';
import RestaurantDashboard from './components/RestaurantDashboard.jsx';
import FoundationDashboard from './components/FoundationDashboard.jsx';
import BuyerDashboard from './components/BuyerDashboard.jsx';
import ProfileDialog from './components/ProfileDialog.jsx';
import { ApiError } from './services/api.js';
import { createAccount, signIn, signOut } from './services/authService.js';
import { getAvailableOffers, reserveOffer } from './services/offerService.js';
import { formatPrice } from './utils/formatters.js';
import { categoryBadgeClass, categoryName } from './utils/categories.js';

function readStoredUser() {
    try { return JSON.parse(sessionStorage.getItem('mesa-user') || 'null'); }
    catch { return null; }
}

export default function App() {
    const [offers, setOffers] = useState([]);
    const [selectedOfferId, setSelectedOfferId] = useState(null);
    const [loading, setLoading] = useState(true);
    const [loadError, setLoadError] = useState('');
    const [notice, setNotice] = useState(null);
    const [submittingOfferId, setSubmittingOfferId] = useState(null);
    const [user, setUser] = useState(readStoredUser);
    const [profileOpen, setProfileOpen] = useState(false);
    const [loginOpen, setLoginOpen] = useState(false);
    const [authInitialMode, setAuthInitialMode] = useState('login');
    const [authInitialAccountType, setAuthInitialAccountType] = useState('comprador');
    const [loginSubmitting, setLoginSubmitting] = useState(false);
    const [loginError, setLoginError] = useState('');

    const selectedOffer = useMemo(
        () => offers.find((offer) => String(offer.ofertaId) === String(selectedOfferId)) ?? null,
        [offers, selectedOfferId]
    );

    const loadOffers = useCallback(async ({ keepNotice = false } = {}) => {
        if (!keepNotice) setNotice(null);
        setLoading(true);
        setLoadError('');
        try {
            const data = await getAvailableOffers();
            setOffers(data);
            setSelectedOfferId((currentId) =>
                data.some((offer) => String(offer.ofertaId) === String(currentId)) ? currentId : null
            );
        } catch (error) {
            setOffers([]);
            setSelectedOfferId(null);
            setLoadError(error.message || 'No fue posible conectar con la aplicación.');
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => { loadOffers(); }, [loadOffers]);

    async function handleReserve(event, offer) {
        event.preventDefault();
        const form = event.currentTarget;
        const cantidad = Number(new FormData(form).get('cantidad'));
        const disponibles = Number(offer.cantidadDisponible);
        if (!Number.isInteger(cantidad) || cantidad <= 0 || cantidad > disponibles) {
            setNotice({ message: `La cantidad debe estar entre 1 y ${disponibles}.`, isError: true });
            return;
        }

        setSubmittingOfferId(String(offer.ofertaId));
        setNotice(null);
        try {
            const result = await reserveOffer(offer.ofertaId, cantidad);
            setNotice({ message: `Reserva #${result.reservaId} confirmada. Estado: ${result.estado}.`, isError: false });
            form.reset();
            await loadOffers({ keepNotice: true });
        } catch (error) {
            if (error instanceof ApiError && error.status === 401) {
                sessionStorage.removeItem('mesa-user');
                setUser(null);
                setLoginOpen(true);
                setNotice({ message: 'Tu sesión venció. Ingresa de nuevo para reservar.', isError: true });
            } else {
                setNotice({ message: error.message || 'No fue posible completar la reserva.', isError: true });
            }
        } finally {
            setSubmittingOfferId(null);
        }
    }

    async function handleAuthSubmit(event, mode, accountType) {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        setLoginSubmitting(true);
        setLoginError('');
        try {
            const credentials = { correo: data.get('correo'), contrasena: data.get('contrasena') };
            if (mode === 'register') {
                let accountData = credentials;
                if (accountType === 'comprador') {
                    accountData = { ...credentials, nombre: data.get('nombre') };
                } else if (accountType === 'fundacion') {
                    accountData = {
                        ...credentials,
                        nombreUsuario: data.get('nombreUsuario'),
                        nombreFundacion: data.get('nombreFundacion'),
                        direccion: data.get('direccion'),
                        telefono: data.get('telefono') || null
                    };
                } else {
                    accountData = {
                        ...credentials,
                        nombreUsuario: data.get('nombreUsuario'),
                        nombreRestaurante: data.get('nombreRestaurante'),
                        direccion: data.get('direccion'),
                        telefono: data.get('telefono') || null,
                        aceptaUsoDireccion: data.get('aceptaUsoDireccion') === 'on'
                    };
                }
                await createAccount(accountType, accountData);
            }
            const sessionUser = await signIn(credentials);
            sessionStorage.setItem('mesa-user', JSON.stringify(sessionUser));
            setUser(sessionUser);
            setLoginOpen(false);
            setNotice({
                message: mode === 'register'
                    ? `Cuenta creada. ¡Bienvenido a Mesa para todos, ${sessionUser.nombre}!`
                    : `Hola, ${sessionUser.nombre}. Ya puedes continuar.`,
                isError: false
            });
        } catch (error) {
            setLoginError(error.message || 'No fue posible iniciar sesión.');
        } finally {
            setLoginSubmitting(false);
        }
    }

    async function handleLogout() {
        try {
            await signOut();
            sessionStorage.removeItem('mesa-user');
            setUser(null);
            setNotice({ message: 'Sesión cerrada.', isError: false });
        } catch (error) {
            setNotice({ message: error.message || 'No se pudo cerrar sesión.', isError: true });
        }
    }

    function openAccount(mode = 'login', accountType = 'comprador') {
        setLoginError('');
        setAuthInitialMode(mode);
        setAuthInitialAccountType(accountType);
        setLoginOpen(true);
    }

    const handleSessionExpired = useCallback(() => {
        sessionStorage.removeItem('mesa-user');
        setUser(null);
        setAuthInitialMode('login');
        setLoginError('Tu sesión venció. Ingresa de nuevo para continuar.');
        setLoginOpen(true);
    }, []);

    const canReserve = user && ['COMPRADOR', 'FUNDACION'].includes(user.rol);

    function handleProfileSaved(profile) {
        setUser((currentUser) => {
            if (!currentUser) return currentUser;
            const updatedUser = { ...currentUser, nombre: profile.nombre };
            sessionStorage.setItem('mesa-user', JSON.stringify(updatedUser));
            return updatedUser;
        });
    }

    if (user?.rol === 'RESTAURANTE') {
        return <>
            <RestaurantDashboard user={user} onLogout={handleLogout} onSessionExpired={handleSessionExpired} onOpenProfile={() => setProfileOpen(true)} />
            <ProfileDialog open={profileOpen} user={user} onClose={() => setProfileOpen(false)} onSessionExpired={handleSessionExpired} onSaved={handleProfileSaved} />
        </>;
    }
    if (user?.rol === 'FUNDACION') {
        return <>
            <FoundationDashboard user={user} onLogout={handleLogout} onSessionExpired={handleSessionExpired} onOpenProfile={() => setProfileOpen(true)} />
            <ProfileDialog open={profileOpen} user={user} onClose={() => setProfileOpen(false)} onSessionExpired={handleSessionExpired} onSaved={handleProfileSaved} />
        </>;
    }
    if (user?.rol === 'COMPRADOR') {
        return <>
            <BuyerDashboard user={user} onLogout={handleLogout} onSessionExpired={handleSessionExpired} onOpenProfile={() => setProfileOpen(true)} />
            <ProfileDialog open={profileOpen} user={user} onClose={() => setProfileOpen(false)} onSessionExpired={handleSessionExpired} onSaved={handleProfileSaved} />
        </>;
    }

    const countLabel = offers.length === 1
        ? '1 oferta disponible para rescatar'
        : `${offers.length} ofertas disponibles para rescatar`;

    return (
        <>
            <header className="topbar" id="top">
                <a className="brand" href="/" aria-label="Mesa para todos, inicio">
                    <span className="brand-mark" aria-hidden="true">m</span>
                    <span className="brand-name">mesa<span>para todos</span></span>
                </a>
                <nav className="main-nav" aria-label="Navegación principal">
                    <a href="#como-funciona">Cómo funciona</a>
                    <a href="#ofertas">Explorar ofertas</a>
                    <a href="#restaurantes">Para restaurantes</a>
                </nav>
                <div className="topbar-actions">
                    {user
                        ? <>
                            <span className="user-greeting">Hola, {user.nombre}</span>
                            <button className="text-button" type="button" onClick={handleLogout}>Salir</button>
                        </>
                        : <>
                            <button className="text-button" type="button" onClick={() => openAccount('login')}>Ingresar</button>
                            <button className="signup-button" type="button" onClick={() => openAccount('register')}>Crear cuenta</button>
                        </>}
                </div>
            </header>

            <main className="page-shell">
                <section className="hero">
                    <div className="hero-copy">
                        <p className="eyebrow hero-eyebrow"><span className="eyebrow-dot" /> BUENO PARA TU MESA, MEJOR PARA TODOS</p>
                        <h1>Una buena comida<br /><em>no debería desperdiciarse.</em></h1>
                        <p className="intro-copy">Conectamos restaurantes con personas y fundaciones para que los alimentos disponibles encuentren una nueva mesa.</p>
                        <div className="hero-actions">
                            <a className="primary-link" href="#ofertas">Explorar ofertas <span aria-hidden="true">↗</span></a>
                            <button className="secondary-link" type="button" onClick={() => openAccount('register')}>Quiero participar</button>
                        </div>
                        <div className="hero-audience"><span aria-hidden="true">✳</span> Para compradores, fundaciones y restaurantes</div>
                    </div>
                    <div className="hero-art" aria-hidden="true">
                        <div className="hero-art-orbit orbit-one" />
                        <div className="hero-art-orbit orbit-two" />
                        <div className="hero-plate"><span>🥬</span><span>🍅</span><span>🥕</span><span>🥑</span><i>+</i></div>
                        <div className="hero-note note-top"><span>✳</span> Aprovechar sabe mejor</div>
                        <div className="hero-note note-bottom"><span className="note-icon">↗</span><span><strong>Una segunda oportunidad</strong><small>Empieza con una oferta cerca de ti</small></span></div>
                    </div>
                </section>

                <section className="how-it-works" id="como-funciona" aria-labelledby="how-title">
                    <div className="how-heading">
                        <p className="eyebrow">UN CICLO SENCILLO</p>
                        <h2 id="how-title">Así de fácil<br />se rescata.</h2>
                        <p>Unimos alimentos disponibles con personas que quieren aprovecharlos.</p>
                    </div>
                    <div className="how-steps">
                        <article className="how-step">
                            <span className="step-number">01</span>
                            <div><h3>El restaurante publica</h3><p>Comparte qué alimentos tiene, cuántos y cuándo recogerlos.</p></div>
                        </article>
                        <article className="how-step">
                            <span className="step-number">02</span>
                            <div><h3>Encuentra algo cerca</h3><p>Compradores y fundaciones exploran el mapa y eligen una oferta.</p></div>
                        </article>
                        <article className="how-step">
                            <span className="step-number">03</span>
                            <div><h3>Reserva y recoge</h3><p>Confirma la cantidad y pasa por ella en el horario indicado.</p></div>
                        </article>
                    </div>
                </section>

                <section className="offer-section" id="ofertas" aria-labelledby="offers-title">
                    <div className="offer-section-heading">
                        <div>
                            <p className="eyebrow">RESCATA ALGO DELICIOSO</p>
                            <h2 id="offers-title">Ofertas cerca de ti</h2>
                            <p>{loading ? 'Buscando alimentos disponibles…' : loadError || countLabel}</p>
                        </div>
                        <button className="refresh-button" type="button" onClick={() => loadOffers()} disabled={loading}>
                            <span aria-hidden="true">↻</span> {loading ? 'Cargando' : 'Actualizar ofertas'}
                        </button>
                    </div>
                    <div className="explorer" aria-label="Explorar ofertas de alimentos">
                    <div className="map-column">
                        <div className="map-heading">
                            <div>
                                <h3>Mapa de ofertas</h3>
                                <p>Selecciona un marcador para ver una oferta.</p>
                            </div>
                            <span className="map-label"><span aria-hidden="true">⌖</span> Ubicaciones de ofertas</span>
                        </div>
                        <OfferMap offers={offers} selectedOfferId={selectedOfferId} onSelect={setSelectedOfferId} />
                        <div className="map-footnote">
                            <span className="legend-dot" /> Ofertas publicadas
                            <span>Mapa © OpenStreetMap</span>
                        </div>
                    </div>

                    <aside className="offers-panel" aria-label="Lista y detalles de ofertas">
                        <div className="panel-heading">
                            <div>
                                <p className="eyebrow">DISPONIBLES AHORA</p>
                                <h3>Elige tu próxima oferta <span className="count-badge">{offers.length}</span></h3>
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
                                        <span className={categoryBadgeClass(offer.categoria)}>{categoryName(offer.categoria)}</span>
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
                            user={user}
                            onLogin={() => openAccount('login')}
                            submitting={String(submittingOfferId) === String(selectedOfferId)}
                            canReserve={Boolean(canReserve)}
                        />
                    </aside>
                    </div>
                </section>

                <section className="restaurant-banner" id="restaurantes">
                    <div className="restaurant-banner-mark" aria-hidden="true">✳</div>
                    <div>
                        <p className="eyebrow">¿TIENES UN RESTAURANTE?</p>
                        <h2>Lo que te sobra puede ser<br />lo que alguien estaba buscando.</h2>
                        <p>Publica tus alimentos disponibles y conecta con personas y fundaciones cerca de ti.</p>
                    </div>
                    <button className="restaurant-cta" type="button" onClick={() => openAccount('register', 'restaurante')}>
                        Crear cuenta de restaurante <span aria-hidden="true">→</span>
                    </button>
                </section>

                <footer className="page-footer">
                    <a className="brand footer-brand" href="#top" aria-label="Mesa para todos, volver al inicio">
                        <span className="brand-mark" aria-hidden="true">m</span>
                        <span className="brand-name">mesa<span>para todos</span></span>
                    </a>
                    <span>Rescatemos alimentos, juntos.</span>
                    <a href="https://www.openstreetmap.org/fixthemap" target="_blank" rel="noreferrer">Mapa © OpenStreetMap</a>
                </footer>
            </main>
            <AccountDialog
                open={loginOpen}
                onClose={() => setLoginOpen(false)}
                initialMode={authInitialMode}
                initialAccountType={authInitialAccountType}
                onSubmit={handleAuthSubmit}
                submitting={loginSubmitting}
                error={loginError}
                onModeChange={() => setLoginError('')}
            />
        </>
    );
}
