package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.domain.Producto;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ProductoAdapter implements ProductoRepositoryPort {

    private final ProductoRepository productoRepository;

    public ProductoAdapter(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public Producto buscarPorId(Long id) {
        ProductoEntity entidad = productoRepository
                .findById(id)
                .orElse(null);

        if (entidad == null) {
            return null;
        }

        return new Producto(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCategoria(),
                entidad.getDescripcion());
    }

    @Override
    @Transactional
    public Producto guardar(Producto producto) {
        ProductoEntity entidad = new ProductoEntity(
                producto.getId(),
                producto.getNombre(),
                producto.getCategoria(),
                producto.getDescripcion());

        ProductoEntity guardada = productoRepository.save(entidad);

        return new Producto(
                guardada.getId(),
                guardada.getNombre(),
                guardada.getCategoria(),
                guardada.getDescripcion());
    }
}