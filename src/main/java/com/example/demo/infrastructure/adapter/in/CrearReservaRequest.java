package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CrearReservaRequest {

    @NotNull 
    private Long usuarioId;

    @Positive 
    private int cantidad;

    public CrearReservaRequest() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}

