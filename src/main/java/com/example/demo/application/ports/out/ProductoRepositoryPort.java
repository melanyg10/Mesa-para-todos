package com.example.demo.application.ports.out;

import com.example.demo.domain.Producto;

public interface ProductoRepositoryPort {

    Producto buscarPorId(Long id);

    Producto guardar(Producto producto);
}