package com.example.demo.infrastructure.adapter.in;

import com.example.demo.domain.Reserva;
import java.time.LocalDateTime;

public class ReservaResponse {

    private final Long reservaId;
    private final Long ofertaId;
    private final Long usuarioId;
    private final int cantidad;
    private final LocalDateTime creadaEn;
    private final LocalDateTime expiraEn;
    private final String estado;

    public ReservaResponse(
            Long reservaId,
            Long ofertaId,
            Long usuarioId,
            int cantidad,
            LocalDateTime creadaEn,
            LocalDateTime expiraEn,
            String estado) {
        this.reservaId = reservaId;
        this.ofertaId = ofertaId;
        this.usuarioId = usuarioId;
        this.cantidad = cantidad;
        this.creadaEn = creadaEn;
        this.expiraEn = expiraEn;
        this.estado = estado;
    }

    public static ReservaResponse desde(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getOferta().getId(),
                reserva.getUsuario().getId(),
                reserva.getCantidad(),
                reserva.getCreadaEn(),
                reserva.getExpiraEn(),
                reserva.getEstado().name());
    }

    public Long getReservaId() {
        return reservaId;
    }

    public Long getOfertaId() {
        return ofertaId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public String getEstado() {
        return estado;
    }
}