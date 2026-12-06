package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Restaurante;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class RestauranteAdapter implements RestauranteRepositoryPort {

    private final RestauranteRepository restauranteRepository;
    private final UsuarioRepositoryPort usuarioRepositoryPort;
    private final UsuarioRepository usuarioJpaRepository;

    public RestauranteAdapter(
            RestauranteRepository restauranteRepository,
            UsuarioRepositoryPort usuarioRepositoryPort,
            UsuarioRepository usuarioJpaRepository) {
        this.restauranteRepository = restauranteRepository;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
        this.usuarioJpaRepository = usuarioJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Restaurante buscarPorId(Long id) {
        RestauranteEntity entidad = restauranteRepository
                .findById(id)
                .orElse(null);

        if (entidad == null) {
            return null;
        }

        return new Restaurante(
                entidad.getId(),
                usuarioRepositoryPort.buscarPorId(
                        entidad.getUsuario().getId()),
                entidad.getNombre(),
                entidad.getDireccion(),
                entidad.getTelefono(),
                entidad.getLatitud(),
                entidad.getLongitud());
    }

    @Override
    @Transactional(readOnly = true)
    public Restaurante buscarPorUsuarioId(Long usuarioId) {
        RestauranteEntity entidad = restauranteRepository
                .findByUsuario_Id(usuarioId);

        if (entidad == null) {
            return null;
        }

        return new Restaurante(
                entidad.getId(),
                usuarioRepositoryPort.buscarPorId(
                        entidad.getUsuario().getId()),
                entidad.getNombre(),
                entidad.getDireccion(),
                entidad.getTelefono(),
                entidad.getLatitud(),
                entidad.getLongitud());
    }

    @Override
    @Transactional
    public Restaurante guardar(Restaurante restaurante) {
        UsuarioEntity usuarioEntidad = usuarioJpaRepository
                .findById(restaurante.getUsuario().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el usuario"));

        RestauranteEntity entidad = new RestauranteEntity(
                restaurante.getId(),
                usuarioEntidad,
                restaurante.getNombre(),
                restaurante.getDireccion(),
                restaurante.getTelefono(),
                restaurante.getLatitud(),
                restaurante.getLongitud());

        RestauranteEntity guardada = restauranteRepository.save(entidad);

        return new Restaurante(
                guardada.getId(),
                restaurante.getUsuario(),
                guardada.getNombre(),
                guardada.getDireccion(),
                guardada.getTelefono(),
                guardada.getLatitud(),
                guardada.getLongitud());
    }

}
