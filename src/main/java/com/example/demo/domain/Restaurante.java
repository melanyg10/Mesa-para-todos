package com.example.demo.domain;

import java.math.BigDecimal;

public class Restaurante {

    private Long id;
    private Usuario usuario;
    private String nombre;
    private String direccion;
    private String telefono;
    private BigDecimal latitud;
    private BigDecimal longitud;

    public Restaurante(
            Usuario usuario,
            String nombre,
            String direccion,
            String telefono,
            BigDecimal latitud,
            BigDecimal longitud) {
        this(null, usuario, nombre, direccion, telefono, latitud, longitud);
    }

    public Restaurante(
            Long id,
            Usuario usuario,
            String nombre,
            String direccion,
            String telefono,
            BigDecimal latitud,
            BigDecimal longitud) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario es obligatorio");
        }

        if (usuario.getRol() != Usuario.Rol.RESTAURANTE) {
            throw new IllegalArgumentException(
                    "La cuenta debe tener el rol RESTAURANTE");
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección es obligatoria");
        }

        if (latitud == null
                || latitud.compareTo(BigDecimal.valueOf(-90)) < 0
                || latitud.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("La latitud no es válida");
        }

        if (longitud == null
                || longitud.compareTo(BigDecimal.valueOf(-180)) < 0
                || longitud.compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("La longitud no es válida");
        }

        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre.trim();
        this.direccion = direccion.trim();
        this.telefono = telefono == null || telefono.isBlank()
                ? null
                : telefono.trim();
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

}
