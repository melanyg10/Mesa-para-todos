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
    private final String productoNombre;
    private final String restauranteNombre;
    private final String direccion;
    private final LocalDateTime recogidaDesde;
    private final LocalDateTime recogidaHasta;
    private final String nombreUsuario;
    private final String correoUsuario;

    public ReservaResponse(
            Long reservaId,
            Long ofertaId,
            Long usuarioId,
            int cantidad,
            LocalDateTime creadaEn,
            LocalDateTime expiraEn,
            String estado,
            String productoNombre,
            String restauranteNombre,
            String direccion,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta,
            String nombreUsuario,
            String correoUsuario) {
        this.reservaId = reservaId;
        this.ofertaId = ofertaId;
        this.usuarioId = usuarioId;
        this.cantidad = cantidad;
        this.creadaEn = creadaEn;
        this.expiraEn = expiraEn;
        this.estado = estado;
        this.productoNombre = productoNombre;
        this.restauranteNombre = restauranteNombre;
        this.direccion = direccion;
        this.recogidaDesde = recogidaDesde;
        this.recogidaHasta = recogidaHasta;
        this.nombreUsuario = nombreUsuario;
        this.correoUsuario = correoUsuario;
    }

    public static ReservaResponse desde(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getOferta().getId(),
                reserva.getUsuario().getId(),
                reserva.getCantidad(),
                reserva.getCreadaEn(),
                reserva.getExpiraEn(),
                reserva.getEstado().name(),
                reserva.getOferta().getProducto().getNombre(),
                reserva.getOferta().getRestaurante().getNombre(),
                reserva.getOferta().getRestaurante().getDireccion(),
                reserva.getOferta().getRecogidaDesde(),
                reserva.getOferta().getRecogidaHasta(),
                reserva.getUsuario().getNombre(),
                reserva.getUsuario().getCorreo());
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

    public String getProductoNombre() { return productoNombre; }

    public String getRestauranteNombre() { return restauranteNombre; }

    public String getDireccion() { return direccion; }

    public LocalDateTime getRecogidaDesde() { return recogidaDesde; }

    public LocalDateTime getRecogidaHasta() { return recogidaHasta; }

    public String getNombreUsuario() { return nombreUsuario; }

    public String getCorreoUsuario() { return correoUsuario; }
}
