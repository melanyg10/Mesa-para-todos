package com.example.demo.domain;

public class Fundacion {

    private Long id;
    private Usuario usuario;
    private String nombre;
    private String direccion;
    private String telefono;

    public Fundacion(
            Usuario usuario,
            String nombre,
            String direccion,
            String telefono) {
        this(null, usuario, nombre, direccion, telefono);
    }

    public Fundacion(
            Long id,
            Usuario usuario,
            String nombre,
            String direccion,
            String telefono) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario es obligatorio");
        }

        if (usuario.getRol() != Usuario.Rol.FUNDACION) {
            throw new IllegalArgumentException(
                    "La cuenta debe tener el rol FUNDACION");
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección es obligatoria");
        }

        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre.trim();
        this.direccion = direccion.trim();
        this.telefono = telefono == null || telefono.isBlank()
                ? null
                : telefono.trim();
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
}