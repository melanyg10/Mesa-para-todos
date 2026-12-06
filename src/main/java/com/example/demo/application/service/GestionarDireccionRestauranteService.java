package com.example.demo.application.service;

import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.application.ports.in.GestionarDireccionRestauranteUseCase;
import com.example.demo.application.ports.out.GeocodificacionPort;
import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.CoordenadasGeograficas;
import com.example.demo.domain.Restaurante;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GestionarDireccionRestauranteService
        implements GestionarDireccionRestauranteUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final RestauranteRepositoryPort restauranteRepository;
    private final GeocodificacionPort geocodificacion;

    public GestionarDireccionRestauranteService(
            UsuarioRepositoryPort usuarioRepository,
            RestauranteRepositoryPort restauranteRepository,
            GeocodificacionPort geocodificacion) {
        this.usuarioRepository = usuarioRepository;
        this.restauranteRepository = restauranteRepository;
        this.geocodificacion = geocodificacion;
    }

    @Override
    @Transactional(readOnly = true)
    public Restaurante obtenerPorUsuario(String correoUsuario) {
        Usuario usuario = obtenerRestauranteActivo(correoUsuario);
        Restaurante restaurante = restauranteRepository.buscarPorUsuarioId(usuario.getId());
        if (restaurante == null) {
            throw new AccesoDenegadoException("La cuenta no tiene un restaurante asociado");
        }
        return restaurante;
    }

    @Override
    @Transactional
    public Restaurante actualizarDireccion(
            String correoUsuario,
            String direccion,
            boolean aceptaUsoDireccion) {
        if (!aceptaUsoDireccion) {
            throw new IllegalArgumentException(
                    "Debes autorizar el uso de la dirección para ubicar el restaurante");
        }

        Restaurante actual = obtenerPorUsuario(correoUsuario);
        CoordenadasGeograficas coordenadas = geocodificacion
                .geocodificarDireccion(direccion)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No encontramos esa dirección. Incluye barrio, municipio y departamento."));

        Restaurante actualizado = new Restaurante(
                actual.getId(),
                actual.getUsuario(),
                actual.getNombre(),
                direccion,
                actual.getTelefono(),
                coordenadas.latitud(),
                coordenadas.longitud());

        return restauranteRepository.guardar(actualizado);
    }

    private Usuario obtenerRestauranteActivo(String correoUsuario) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE) {
            throw new AccesoDenegadoException(
                    "Solo un restaurante puede consultar o corregir su dirección");
        }
        return usuario;
    }
}
