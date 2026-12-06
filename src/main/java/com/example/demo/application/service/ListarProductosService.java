package com.example.demo.application.service;

import com.example.demo.application.ports.in.ListarProductosUseCase;
import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.domain.Producto;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListarProductosService implements ListarProductosUseCase {

    private final ProductoRepositoryPort productoRepository;

    public ListarProductosService(ProductoRepositoryPort productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return productoRepository.listarTodos();
    }
}