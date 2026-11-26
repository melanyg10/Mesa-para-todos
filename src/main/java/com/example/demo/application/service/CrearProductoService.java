package com.example.demo.application.service;

import org.springframework.stereotype.Service;
import com.example.demo.application.ports.in.CrearProductoUseCase;
import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.domain.Producto;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrearProductoService implements CrearProductoUseCase {

    private final ProductoRepositoryPort productoRepository;

    public CrearProductoService(ProductoRepositoryPort productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional
    public Producto crear(
            String nombre,
            Producto.Categoria categoria,
            String descripcion) {
        Producto producto = new Producto(nombre, categoria, descripcion);

        return productoRepository.guardar(producto);
    }
}
