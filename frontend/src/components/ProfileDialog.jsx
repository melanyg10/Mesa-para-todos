import { useEffect, useState } from 'react';
import { ApiError } from '../services/api.js';
import { getMyProfile, updateMyProfile } from '../services/profileService.js';

export default function ProfileDialog({ open, user, onClose, onSessionExpired, onSaved }) {
    const [profile, setProfile] = useState(null);
    const [form, setForm] = useState({});
    const [acceptAddress, setAcceptAddress] = useState(false);
    const [loading, setLoading] = useState(false);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');
    const isBusiness = user?.rol === 'RESTAURANTE' || user?.rol === 'FUNDACION';
    const isRestaurant = user?.rol === 'RESTAURANTE';

    useEffect(() => {
        if (!open) return;
        let cancelled = false;
        setLoading(true);
        setError('');
        setMessage('');
        getMyProfile()
            .then((data) => {
                if (cancelled) return;
                setProfile(data);
                setForm({
                    nombre: data.nombre || '',
                    telefono: data.telefono || '',
                    nombreOrganizacion: data.nombreOrganizacion || '',
                    direccion: data.direccion || ''
                });
            })
            .catch((requestError) => {
                if (cancelled) return;
                if (requestError instanceof ApiError && requestError.status === 401) onSessionExpired?.();
                else setError(requestError.message || 'No fue posible cargar tus datos.');
            })
            .finally(() => { if (!cancelled) setLoading(false); });
        return () => { cancelled = true; };
    }, [open, onSessionExpired]);

    if (!open) return null;

    function updateField(event) {
        setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
    }

    async function submit(event) {
        event.preventDefault();
        setError('');
        setMessage('');
        const addressChanged = isRestaurant && form.direccion.trim() !== (profile?.direccion || '').trim();
        if (addressChanged && !acceptAddress) {
            setError('Autoriza el uso de la dirección para actualizar la ubicación del restaurante.');
            return;
        }

        setSaving(true);
        try {
            const updated = await updateMyProfile({
                nombre: form.nombre,
                telefono: form.telefono || null,
                nombreOrganizacion: isBusiness ? form.nombreOrganizacion : null,
                direccion: isBusiness ? form.direccion : null,
                aceptaUsoDireccion: isRestaurant && addressChanged && acceptAddress
            });
            setProfile(updated);
            setForm({
                nombre: updated.nombre || '',
                telefono: updated.telefono || '',
                nombreOrganizacion: updated.nombreOrganizacion || '',
                direccion: updated.direccion || ''
            });
            setAcceptAddress(false);
            setMessage('Tus datos se actualizaron correctamente.');
            onSaved?.(updated);
        } catch (requestError) {
            if (requestError instanceof ApiError && requestError.status === 401) onSessionExpired?.();
            else setError(requestError.message || 'No fue posible guardar tus cambios.');
        } finally {
            setSaving(false);
        }
    }

    return <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
        <section className="login-modal profile-modal" role="dialog" aria-modal="true" aria-labelledby="profile-title">
            <button className="modal-close" type="button" aria-label="Cerrar perfil" onClick={onClose}>×</button>
            <p className="eyebrow">MI CUENTA</p>
            <h2 id="profile-title">Mi perfil</h2>
            <p className="login-copy">Consulta y actualiza tus datos de contacto.</p>
            {loading ? <div className="empty-dashboard"><span className="loader" /> Cargando tu perfil…</div> : <form className="profile-form" onSubmit={submit}>
                <label>Nombre de contacto<input name="nombre" value={form.nombre || ''} onChange={updateField} maxLength="120" autoComplete="name" required /></label>
                <label>Correo electrónico<input value={profile?.correo || user?.correo || ''} disabled readOnly /></label>
                {isBusiness && <label>{isRestaurant ? 'Nombre del restaurante' : 'Nombre de la fundación'}<input name="nombreOrganizacion" value={form.nombreOrganizacion || ''} onChange={updateField} maxLength="150" required /></label>}
                <label>Teléfono <span className="optional-label">(opcional)</span><input name="telefono" type="tel" value={form.telefono || ''} onChange={updateField} maxLength="30" autoComplete="tel" /></label>
                {isBusiness && <label>Dirección {isRestaurant ? 'del restaurante' : 'de la fundación'}<input name="direccion" value={form.direccion || ''} onChange={updateField} maxLength="250" autoComplete="street-address" required /></label>}
                {isRestaurant && form.direccion?.trim() !== (profile?.direccion || '').trim() && <label className="profile-consent"><input type="checkbox" checked={acceptAddress} onChange={(event) => setAcceptAddress(event.target.checked)} /><span>Autorizo usar esta dirección para ubicar el restaurante en el mapa.</span></label>}
                {error && <p className="login-error" role="alert">{error}</p>}
                {message && <p className="profile-success" role="status">{message}</p>}
                <div className="profile-actions"><button className="secondary-link" type="button" onClick={onClose}>Cerrar</button><button className="reserve-button" type="submit" disabled={saving || !profile}>{saving ? 'Guardando…' : 'Guardar cambios'}</button></div>
            </form>}
        </section>
    </div>;
}
