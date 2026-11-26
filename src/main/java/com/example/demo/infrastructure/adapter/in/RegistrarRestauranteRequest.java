package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class RegistrarRestauranteRequest {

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
    private String nombreRestaurante;

    @NotBlank
    @Size(max = 250)
    private String direccion;

    @Size(max = 30)
    private String telefono;

    @NotNull
    @DecimalMin("-90")
    @DecimalMax("90")
    private BigDecimal latitud;

    @NotNull
    @DecimalMin("-180")
    @DecimalMax("180")
    private BigDecimal longitud;

    public RegistrarRestauranteRequest() {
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

    public String getNombreRestaurante() {
        return nombreRestaurante;
    }

    public void setNombreRestaurante(String nombreRestaurante) {
        this.nombreRestaurante = nombreRestaurante;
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

    public BigDecimal getLatitud() {
        return latitud;
    }

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
    }
}