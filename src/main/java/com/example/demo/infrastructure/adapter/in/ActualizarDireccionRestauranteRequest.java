package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ActualizarDireccionRestauranteRequest {

    @NotBlank
    @Size(max = 250)
    private String direccion;

    @AssertTrue(message = "Debes autorizar el uso de la dirección para ubicar el restaurante")
    private boolean aceptaUsoDireccion;

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public boolean isAceptaUsoDireccion() {
        return aceptaUsoDireccion;
    }

    public void setAceptaUsoDireccion(boolean aceptaUsoDireccion) {
        this.aceptaUsoDireccion = aceptaUsoDireccion;
    }
}
