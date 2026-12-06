package com.example.demo.infrastructure.adapter.in;

import com.example.demo.domain.Oferta;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OfertaMapaResponse {

    private final Long ofertaId;
    private final Long restauranteId;
    private final String restauranteNombre;
    private final String direccion;
    private final BigDecimal latitud;
    private final BigDecimal longitud;
    private final Long productoId;
    private final String productoNombre;
    private final String categoria;
    private final int cantidadDisponible;
    private final String unidad;
    private final BigDecimal precioUnitario;
    private final LocalDateTime venceEn;
    private final LocalDateTime recogidaDesde;
    private final LocalDateTime recogidaHasta;
    private final String estado;

    public OfertaMapaResponse(
            Long ofertaId,
            Long restauranteId,
            String restauranteNombre,
            String direccion,
            BigDecimal latitud,
            BigDecimal longitud,
            Long productoId,
            String productoNombre,
            String categoria,
            int cantidadDisponible,
            String unidad,
            BigDecimal precioUnitario,
            LocalDateTime venceEn,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta,
            String estado) {
        this.ofertaId = ofertaId;
        this.restauranteId = restauranteId;
        this.restauranteNombre = restauranteNombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.productoId = productoId;
        this.productoNombre = productoNombre;
        this.categoria = categoria;
        this.cantidadDisponible = cantidadDisponible;
        this.unidad = unidad;
        this.precioUnitario = precioUnitario;
        this.venceEn = venceEn;
        this.recogidaDesde = recogidaDesde;
        this.recogidaHasta = recogidaHasta;
        this.estado = estado;

    }

    public static OfertaMapaResponse desde(Oferta oferta) {
        return new OfertaMapaResponse(
                oferta.getId(),
                oferta.getRestaurante().getId(),
                oferta.getRestaurante().getNombre(),
                oferta.getRestaurante().getDireccion(),
                oferta.getRestaurante().getLatitud(),
                oferta.getRestaurante().getLongitud(),
                oferta.getProducto().getId(),
                oferta.getProducto().getNombre(),
                oferta.getProducto().getCategoria().name(),
                oferta.getCantidadDisponible(),
                oferta.getUnidad(),
                oferta.getPrecioUnitario(),
                oferta.getVenceEn(),
                oferta.getRecogidaDesde(),
                oferta.getRecogidaHasta(),
                oferta.getEstado().name());
    }

    public Long getOfertaId() {
        return ofertaId;
    }

    public Long getRestauranteId() {
        return restauranteId;
    }

    public String getRestauranteNombre() {
        return restauranteNombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public Long getProductoId() {
        return productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public String getUnidad() {
        return unidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public LocalDateTime getVenceEn() {
        return venceEn;
    }

    public LocalDateTime getRecogidaDesde() {
        return recogidaDesde;
    }

    public LocalDateTime getRecogidaHasta() {
        return recogidaHasta;
    }

    public String getEstado() {
    return estado;
}
}
