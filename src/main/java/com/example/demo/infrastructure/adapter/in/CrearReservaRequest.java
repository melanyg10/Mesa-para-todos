package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.Positive;

public class CrearReservaRequest {

    @Positive 
    private int cantidad;

    public CrearReservaRequest() {
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}

