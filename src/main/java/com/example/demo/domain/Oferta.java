package com.example.demo.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Oferta {

    public enum Estado {
        BORRADOR,
        PUBLICADA,
        AGOTADA,
        VENCIDA,
        RETIRADA
    }

    private Long id;
    private Restaurante restaurante;
    private Producto producto;
    private int cantidadInicial;
    private int cantidadDisponible;
    private String unidad;
    private BigDecimal precioUnitario;
    private LocalDateTime venceEn;
    private LocalDateTime recogidaDesde;
    private LocalDateTime recogidaHasta;
    private Estado estado;

    public Oferta(
            Restaurante restaurante,
            Producto producto,
            int cantidadInicial,
            String unidad,
            BigDecimal precioUnitario,
            LocalDateTime venceEn,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta) {
        this(
                null,
                restaurante,
                producto,
                cantidadInicial,
                cantidadInicial,
                unidad,
                precioUnitario,
                venceEn,
                recogidaDesde,
                recogidaHasta,
                Estado.BORRADOR);
    }

    public Oferta(
            Long id,
            Restaurante restaurante,
            Producto producto,
            int cantidadInicial,
            int cantidadDisponible,
            String unidad,
            BigDecimal precioUnitario,
            LocalDateTime venceEn,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta,
            Estado estado) {
        if (restaurante == null || producto == null) {
            throw new IllegalArgumentException(
                    "El restaurante y el producto son obligatorios");
        }

        if (cantidadInicial <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad inicial debe ser mayor que cero");
        }

        if (cantidadDisponible < 0 || cantidadDisponible > cantidadInicial) {
            throw new IllegalArgumentException(
                    "La cantidad disponible debe estar entre cero y la cantidad inicial");
        }

        if (unidad == null || unidad.isBlank()) {
            throw new IllegalArgumentException("La unidad es obligatoria");
        }

        if (precioUnitario == null
                || precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El precio unitario no puede ser negativo");
        }

        if (venceEn == null || recogidaDesde == null || recogidaHasta == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias");
        }

        if (!recogidaDesde.isBefore(recogidaHasta)) {
            throw new IllegalArgumentException(
                    "El inicio de recogida debe ser anterior al final");
        }

        if (recogidaHasta.isAfter(venceEn)) {
            throw new IllegalArgumentException(
                    "La recogida no puede terminar después del vencimiento");
        }

        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        this.id = id;
        this.restaurante = restaurante;
        this.producto = producto;
        this.cantidadInicial = cantidadInicial;
        this.cantidadDisponible = cantidadDisponible;
        this.unidad = unidad.trim();
        this.precioUnitario = precioUnitario;
        this.venceEn = venceEn;
        this.recogidaDesde = recogidaDesde;
        this.recogidaHasta = recogidaHasta;
        this.estado = estado;
    }

    public void publicar(LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        if (!venceEn.isAfter(ahora)) {
            throw new IllegalStateException(
                    "No se puede publicar una oferta vencida");
        }

        if (!recogidaHasta.isAfter(ahora)) {
            throw new IllegalStateException(
                    "No se puede publicar una oferta cuya recogida ya terminó");
        }

        if (estado != Estado.BORRADOR) {
            throw new IllegalStateException(
                    "Solo se puede publicar una oferta en borrador");
        }

        estado = Estado.PUBLICADA;
    }

    public void reservar(int cantidad, LocalDateTime ahora) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a reservar debe ser mayor que cero");
        }

        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        if (estado != Estado.PUBLICADA) {
            throw new IllegalStateException("La oferta no está publicada");
        }

        if (!venceEn.isAfter(ahora)) {
            estado = Estado.VENCIDA;
            throw new IllegalStateException("La oferta ya venció");
        }

        if (!recogidaHasta.isAfter(ahora)) {
            throw new IllegalStateException(
                    "La ventana de recogida ya terminó");
        }

        if (cantidad > cantidadDisponible) {
            throw new IllegalStateException(
                    "No hay suficiente cantidad disponible");
        }

        cantidadDisponible -= cantidad;

        if (cantidadDisponible == 0) {
            estado = Estado.AGOTADA;
        }
    }

    public void liberar(int cantidad, LocalDateTime ahora) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a liberar debe ser mayor que cero");
        }

        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        if (cantidadDisponible + cantidad > cantidadInicial) {
            throw new IllegalStateException(
                    "La cantidad liberada supera la cantidad inicial");
        }

        cantidadDisponible += cantidad;

        if (estado == Estado.BORRADOR
                || estado == Estado.RETIRADA
                || estado == Estado.VENCIDA) {
            return;
        }

        if (!venceEn.isAfter(ahora)) {
            estado = Estado.VENCIDA;
        } else if (estado == Estado.AGOTADA && cantidadDisponible > 0) {
            estado = Estado.PUBLICADA;
        }
    }

    public void retirar() {
        if (estado != Estado.BORRADOR && estado != Estado.PUBLICADA) {
            throw new IllegalStateException(
                    "Solo se puede retirar una oferta en borrador o publicada");
        }

        estado = Estado.RETIRADA;
    }

    public void marcarVencidaSiCorresponde(LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        if ((estado == Estado.PUBLICADA || estado == Estado.AGOTADA)
                && !venceEn.isAfter(ahora)) {
            estado = Estado.VENCIDA;
        }
    }

    public Long getId() {
        return id;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public Producto getProducto() {
        return producto;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public int getCantidadInicial() {
        return cantidadInicial;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public String getUnidad() {
        return unidad;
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

    public Estado getEstado() {
        return estado;
    }
}
