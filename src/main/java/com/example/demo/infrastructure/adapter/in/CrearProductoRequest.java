package com.example.demo.infrastructure.adapter.in;

import com.example.demo.domain.Producto.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CrearProductoRequest {

    @NotBlank 
    private String nombre;

    @NotNull 
    private Categoria categoria;

    @Size(max = 500)
    private String descripcion;

    public CrearProductoRequest() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
    


