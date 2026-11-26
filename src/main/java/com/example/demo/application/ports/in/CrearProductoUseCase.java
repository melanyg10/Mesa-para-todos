package com.example.demo.application.ports.in;

import com.example.demo.domain.Producto;

public interface CrearProductoUseCase {

    Producto crear(
        String nombre,
        Producto.Categoria categoria,
        String descripcion);    
}
