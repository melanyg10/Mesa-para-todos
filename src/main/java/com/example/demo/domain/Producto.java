package com.example.demo.domain;

public class Producto {

    public enum Categoria {
        FRUTAS_VERDURAS,
        PANADERIA,
        LACTEOS,
        CARNES,
        COMIDA_PREPARADA,
        BEBIDAS,
        OTROS
    }

    private Long id;
    private String nombre;
    private Categoria categoria;
    private String descripcion;

    public Producto(
            String nombre,
            Categoria categoria,
            String descripcion) {
        this(null, nombre, categoria, descripcion);
    }

    public Producto(
            Long id,
            String nombre,
            Categoria categoria,
            String descripcion) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (categoria == null) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.categoria = categoria;
        this.descripcion = descripcion == null || descripcion.isBlank()
                ? null
                : descripcion.trim();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }
}