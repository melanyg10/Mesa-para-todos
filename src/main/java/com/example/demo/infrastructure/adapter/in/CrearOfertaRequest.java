package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CrearOfertaRequest {

    @NotNull
    private Long restauranteId;

    @NotNull
    private Long productoId;

    @Positive
    private int cantidadInicial;

    @NotBlank
    private String unidad;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal precioUnitario;

    @NotNull
    private LocalDateTime venceEn;

    @NotNull
    private LocalDateTime recogidaDesde;

    @NotNull
    private LocalDateTime recogidaHasta;

    public CrearOfertaRequest() {
    }

    public Long getRestauranteId() {
        return restauranteId;
    }

    public void setRestauranteId(Long restauranteId) {
        this.restauranteId = restauranteId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public int getCantidadInicial() {
        return cantidadInicial;
    }

    public void setCantidadInicial(int cantidadInicial) {
        this.cantidadInicial = cantidadInicial;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public LocalDateTime getVenceEn() {
        return venceEn;
    }

    public void setVenceEn(LocalDateTime venceEn) {
        this.venceEn = venceEn;
    }

    public LocalDateTime getRecogidaDesde() {
        return recogidaDesde;
    }

    public void setRecogidaDesde(LocalDateTime recogidaDesde) {
        this.recogidaDesde = recogidaDesde;
    }

    public LocalDateTime getRecogidaHasta() {
        return recogidaHasta;
    }

    public void setRecogidaHasta(LocalDateTime recogidaHasta) {
        this.recogidaHasta = recogidaHasta;
    }
}