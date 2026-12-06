package com.example.demo.application.service;

import com.example.demo.application.ports.in.ListarOfertasUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Restaurante;
import com.example.demo.domain.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListarOfertasService implements ListarOfertasUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final RestauranteRepositoryPort restauranteRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public ListarOfertasService(
            OfertaRepositoryPort ofertaRepository,
            RestauranteRepositoryPort restauranteRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.ofertaRepository = ofertaRepository;
        this.restauranteRepository = restauranteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Oferta> listar(LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        return ofertaRepository.buscarDisponibles(ahora);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Oferta> listarPorRestaurante(
            Long restauranteId,
            String correoUsuario) {
        if (restauranteId == null) {
            throw new IllegalArgumentException(
                    "El restaurante es obligatorio");
        }

        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        Restaurante restaurante = usuario == null
                ? null
                : restauranteRepository.buscarPorUsuarioId(usuario.getId());

        if (usuario == null
                || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE
                || restaurante == null
                || !restaurante.getId().equals(restauranteId)) {
            throw new AccesoDenegadoException(
                    "Solo puedes consultar las ofertas de tu restaurante");
        }

        return ofertaRepository.buscarPorRestauranteId(restauranteId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Oferta> listarPorUsuario(String correoUsuario) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        Restaurante restaurante = usuario == null ? null
                : restauranteRepository.buscarPorUsuarioId(usuario.getId());
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE || restaurante == null) {
            throw new AccesoDenegadoException("Solo un restaurante puede consultar sus ofertas");
        }
        return ofertaRepository.buscarPorRestauranteId(restaurante.getId());
    }
}
