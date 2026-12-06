package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrarFundacionRequest {

    @NotBlank
    @Size(max = 120)
    private String nombreUsuario;

    @NotBlank
    @Email
    @Size(max = 180)
    private String correo;

    @NotBlank
    @Size(min = 8)
    private String contrasena;

    @NotBlank
    @Size(max = 150)
    private String nombreFundacion;

    @NotBlank
    @Size(max = 250)
    private String direccion;

    @Size(max = 30)
    private String telefono;

    public RegistrarFundacionRequest() {
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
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

    public String getNombreFundacion() {
        return nombreFundacion;
    }

    public void setNombreFundacion(String nombreFundacion) {
        this.nombreFundacion = nombreFundacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}