package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IniciarSesionRequest {

    @NotBlank
    @Email
    @Size(max = 180)
    private String correo;

    @NotBlank
    private String contrasena;

    public IniciarSesionRequest() {
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
