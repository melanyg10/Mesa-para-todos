package com.example.demo.domain;

import java.time.LocalDateTime;

public class Reserva {

    public enum Estado {
        CONFIRMADA,
        CANCELADA,
        EXPIRADA,
        ENTREGADA,
        RECIBIDA
    }

    private Long id;
    private Oferta oferta;
    private Usuario usuario;
    private int cantidad;
    private LocalDateTime creadaEn;
    private LocalDateTime expiraEn;
    private Estado estado;

    public Reserva(
            Oferta oferta,
            Usuario usuario,
            int cantidad,
            LocalDateTime creadaEn,
            LocalDateTime expiraEn) {
        this(
                null,
                oferta,
                usuario,
                cantidad,
                creadaEn,
                expiraEn,
                Estado.CONFIRMADA);
    }

    public Reserva(
            Long id,
            Oferta oferta,
            Usuario usuario,
            int cantidad,
            LocalDateTime creadaEn,
            LocalDateTime expiraEn,
            Estado estado) {
        if (oferta == null || usuario == null) {
            throw new IllegalArgumentException(
                    "La oferta y el usuario son obligatorios");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero");
        }

        if (creadaEn == null || expiraEn == null) {
            throw new IllegalArgumentException(
                    "Las fechas son obligatorias");
        }

        if (!expiraEn.isAfter(creadaEn)) {
            throw new IllegalArgumentException(
                    "La reserva debe expirar después de ser creada");
        }

        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        this.id = id;
        this.oferta = oferta;
        this.usuario = usuario;
        this.cantidad = cantidad;
        this.creadaEn = creadaEn;
        this.expiraEn = expiraEn;
        this.estado = estado;
    }

    public void cancelar() {
        if (estado != Estado.CONFIRMADA) {
            throw new IllegalStateException(
                    "Solo se puede cancelar una reserva confirmada");
        }

        estado = Estado.CANCELADA;
    }

    public void expirar(LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        if (estado != Estado.CONFIRMADA) {
            throw new IllegalStateException(
                    "Solo se puede expirar una reserva confirmada");
        }

        if (ahora.isBefore(expiraEn)) {
            throw new IllegalStateException(
                    "La reserva todavía no ha vencido");
        }

        estado = Estado.EXPIRADA;
    }

    public void marcarComoEntregada() {
        if (estado != Estado.CONFIRMADA) {
            throw new IllegalStateException(
                    "Solo se puede entregar una reserva confirmada");
        }

        estado = Estado.ENTREGADA;
    }

    public void marcarComoRecibida() {
        if (estado != Estado.ENTREGADA) {
            throw new IllegalStateException(
                    "Solo se puede confirmar la recepción de una reserva entregada");
        }

        estado = Estado.RECIBIDA;
    }

    public Long getId() {
        return id;
    }

    public Oferta getOferta() {
        return oferta;
    }

    public Usuario getUsuario() {
        return usuario;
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

    public Estado getEstado() {
        return estado;
    }
}
