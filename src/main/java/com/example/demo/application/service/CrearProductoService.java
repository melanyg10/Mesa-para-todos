package com.example.demo.application.service;

import org.springframework.stereotype.Service;
import com.example.demo.application.ports.in.CrearProductoUseCase;
import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.domain.Producto;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Usuario;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrearProductoService implements CrearProductoUseCase {

    private final ProductoRepositoryPort productoRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public CrearProductoService(
            ProductoRepositoryPort productoRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Producto crear(
            String correoUsuario,
            String nombre,
            Producto.Categoria categoria,
            String descripcion) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE) {
            throw new AccesoDenegadoException(
                    "Solo un restaurante puede agregar productos al catálogo");
        }

        Producto producto = new Producto(nombre, categoria, descripcion);

        return productoRepository.guardar(producto);
    }
}
