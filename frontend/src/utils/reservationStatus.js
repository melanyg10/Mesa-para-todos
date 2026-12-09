const LABELS = {
    CONFIRMADA: 'Confirmada',
    ENTREGADA: 'Entregada por el restaurante',
    RECIBIDA: 'Recibida',
    CANCELADA: 'Cancelada',
    EXPIRADA: 'Vencida'
};

export function reservationStatusLabel(status) {
    return LABELS[status] || status || 'Sin estado';
}
