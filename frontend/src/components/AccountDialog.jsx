import { useEffect, useState } from 'react';

const ACCOUNT_TYPES = [
    { id: 'comprador', label: 'Comprador', description: 'Quiero encontrar y reservar alimentos.' },
    { id: 'fundacion', label: 'Fundación', description: 'Quiero rescatar alimentos para mi comunidad.' },
    { id: 'restaurante', label: 'Restaurante', description: 'Quiero publicar alimentos disponibles.' }
];

export default function AccountDialog({ open, initialMode, initialAccountType, onClose, onSubmit, submitting, error, onModeChange }) {
    const [mode, setMode] = useState('login');
    const [accountType, setAccountType] = useState('comprador');
    useEffect(() => {
        if (open) {
            setMode(initialMode);
            setAccountType(initialAccountType);
        }
    }, [open, initialMode, initialAccountType]);

    if (!open) return null;
    const isRestaurant = accountType === 'restaurante';

    return (
        <div
            className="modal-backdrop"
            role="presentation"
            onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}
        >
            <section className="login-modal account-modal" role="dialog" aria-modal="true" aria-labelledby="account-title">
                <button className="modal-close" type="button" aria-label="Cerrar" onClick={onClose}>×</button>
                <p className="eyebrow">MESA PARA TODOS</p>
                <h2 id="account-title">{mode === 'login' ? 'Qué bueno tenerte de vuelta' : 'Únete a la comunidad'}</h2>
                <p className="login-copy">
                    {mode === 'login' ? 'Ingresa para continuar y gestionar tus reservas.' : 'Crea tu cuenta gratis y empieza a rescatar alimentos.'}
                </p>

                <div className="account-mode-switch" role="tablist" aria-label="Acceso a la cuenta">
                    <button type="button" role="tab" aria-selected={mode === 'login'} className={mode === 'login' ? 'is-active' : ''} onClick={() => { setMode('login'); onModeChange(); }}>Ingresar</button>
                    <button type="button" role="tab" aria-selected={mode === 'register'} className={mode === 'register' ? 'is-active' : ''} onClick={() => { setMode('register'); onModeChange(); }}>Crear cuenta</button>
                </div>

                <form className="login-form" onSubmit={(event) => onSubmit(event, mode, accountType)}>
                    {mode === 'register' && (
                        <>
                            <fieldset className="account-type-fieldset">
                                <legend>¿Cómo quieres participar?</legend>
                                <div className="account-type-options">
                                    {ACCOUNT_TYPES.map((type) => (
                                        <button
                                            className={`account-type-option${accountType === type.id ? ' is-selected' : ''}`}
                                            type="button"
                                            key={type.id}
                                            aria-pressed={accountType === type.id}
                                            onClick={() => setAccountType(type.id)}
                                        >
                                            <strong>{type.label}</strong>
                                            <span>{type.description}</span>
                                        </button>
                                    ))}
                                </div>
                            </fieldset>
                            <label htmlFor="account-name">{isRestaurant ? 'Tu nombre' : 'Nombre completo'}</label>
                            <input id="account-name" name={isRestaurant || accountType === 'fundacion' ? 'nombreUsuario' : 'nombre'} maxLength="120" autoComplete="name" required />
                            {accountType === 'fundacion' && <>
                                <label htmlFor="foundation-name">Nombre de la fundación</label>
                                <input id="foundation-name" name="nombreFundacion" maxLength="150" required />
                                <label htmlFor="foundation-address">Dirección</label>
                                <input id="foundation-address" name="direccion" maxLength="250" required />
                                <label htmlFor="foundation-phone">Teléfono <span className="optional-label">(opcional)</span></label>
                                <input id="foundation-phone" name="telefono" type="tel" maxLength="30" autoComplete="tel" />
                            </>}
                            {isRestaurant && <>
                                <label htmlFor="restaurant-name">Nombre del restaurante</label>
                                <input id="restaurant-name" name="nombreRestaurante" maxLength="150" autoComplete="organization" required />
                                <label htmlFor="restaurant-address">Dirección del restaurante</label>
                                <input id="restaurant-address" name="direccion" maxLength="250" autoComplete="street-address" required />
                                <p className="address-help">Incluye calle, número, ciudad y departamento para ubicarlo correctamente.</p>
                                <label htmlFor="restaurant-phone">Teléfono <span className="optional-label">(opcional)</span></label>
                                <input id="restaurant-phone" name="telefono" type="tel" maxLength="30" autoComplete="tel" />
                                <label className="address-consent" htmlFor="address-consent">
                                    <input id="address-consent" name="aceptaUsoDireccion" type="checkbox" required />
                                    <span>
                                        <strong>Autorizo usar esta dirección para ubicar mi restaurante en el mapa.</strong>
                                        <small>Se consultará OpenStreetMap para obtener sus coordenadas y guardarlas en la cuenta.</small>
                                    </span>
                                </label>
                            </>}
                        </>
                    )}
                    <label htmlFor="login-email">Correo electrónico</label>
                    <input id="login-email" name="correo" type="email" maxLength="180" autoComplete="email" required />
                    <label htmlFor="login-password">Contraseña</label>
                    <input id="login-password" name="contrasena" type="password" minLength={mode === 'register' ? 8 : undefined} autoComplete={mode === 'login' ? 'current-password' : 'new-password'} required />
                    {error && <p className="login-error" role="alert">{error}</p>}
                    <button className="reserve-button" type="submit" disabled={submitting}>
                        {submitting ? (mode === 'login' ? 'Ingresando…' : 'Creando cuenta…') : (mode === 'login' ? 'Ingresar' : 'Crear mi cuenta')}
                    </button>
                </form>
                {mode === 'register' && <p className="account-terms">Al crear tu cuenta, ayudas a que más alimentos lleguen a quienes los necesitan.</p>}
            </section>
        </div>
    );
}
