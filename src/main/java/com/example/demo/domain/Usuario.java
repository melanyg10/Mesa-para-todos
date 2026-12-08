package com.example.demo.domain;

import java.util.Locale;

public class Usuario {

    public enum Rol {
        COMPRADOR,
        RESTAURANTE,
        FUNDACION
    }

    private Long id;
    private String nombre;
    private String correo;
    private String passwordHash;
    private Rol rol;
    private boolean activo;
    private String telefono;

    public Usuario(
            String nombre,
            String correo,
            String passwordHash,
            Rol rol) {
        this(null, nombre, correo, passwordHash, rol, true);
    }

    public Usuario(
            Long id,
            String nombre,
            String correo,
            String passwordHash,
            Rol rol,
            boolean activo) {
        this(id, nombre, correo, passwordHash, rol, activo, null);
    }

    public Usuario(
            Long id,
            String nombre,
            String correo,
            String passwordHash,
            Rol rol,
            boolean activo,
            String telefono) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña cifrada es obligatoria");
        }

        if (rol == null) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.correo = correo.trim().toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.activo = activo;
        this.telefono = telefono == null || telefono.isBlank()
                ? null
                : telefono.trim();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public String getTelefono() {
        return telefono;
    }

}
