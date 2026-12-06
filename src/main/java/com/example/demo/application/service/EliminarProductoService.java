package com.example.demo.application.service;

import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.application.ports.in.EliminarProductoUseCase;
import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Producto;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EliminarProductoService implements EliminarProductoUseCase {

    private final ProductoRepositoryPort productoRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public EliminarProductoService(
            ProductoRepositoryPort productoRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public void eliminar(String correoUsuario, Long productoId) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE) {
            throw new AccesoDenegadoException(
                    "Solo un restaurante activo puede eliminar productos del catálogo");
        }

        if (productoId == null) {
            throw new IllegalArgumentException("El ID del producto es obligatorio");
        }

        Producto producto = productoRepository.buscarPorId(productoId);
        if (producto == null) {
            throw new IllegalArgumentException("No se encontró el producto");
        }

        if (productoRepository.estaEnUso(productoId)) {
            throw new IllegalStateException(
                    "No se puede eliminar el producto porque está asociado a una o más ofertas");
        }

        productoRepository.eliminar(productoId);
    }
}
