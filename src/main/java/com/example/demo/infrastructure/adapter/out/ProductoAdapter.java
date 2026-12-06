package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.domain.Producto;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ProductoAdapter implements ProductoRepositoryPort {

    private final ProductoRepository productoRepository;
    private final OfertaRepository ofertaRepository;

    public ProductoAdapter(
            ProductoRepository productoRepository,
            OfertaRepository ofertaRepository) {
        this.productoRepository = productoRepository;
        this.ofertaRepository = ofertaRepository;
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

    @Override
    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return productoRepository.findAll()
                .stream()
                .map(entidad -> new Producto(
                        entidad.getId(),
                        entidad.getNombre(),
                        entidad.getCategoria(),
                        entidad.getDescripcion()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estaEnUso(Long id) {
        return ofertaRepository.existsByProducto_Id(id);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        productoRepository.deleteById(id);
    }
}
