package com.example.demo.application.service;

import com.example.demo.application.ports.in.ListarReservasUseCase;
import com.example.demo.application.ports.out.ReservaRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Reserva;
import com.example.demo.domain.Usuario;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListarReservasService implements ListarReservasUseCase {

    private final ReservaRepositoryPort reservaRepository;
    private final UsuarioRepositoryPort usuarioRepository;
    private final RestauranteRepositoryPort restauranteRepository;

    public ListarReservasService(
            ReservaRepositoryPort reservaRepository,
            UsuarioRepositoryPort usuarioRepository,
            RestauranteRepositoryPort restauranteRepository) {
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.restauranteRepository = restauranteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorUsuario(String correoUsuario) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || (usuario.getRol() != Usuario.Rol.COMPRADOR
                && usuario.getRol() != Usuario.Rol.FUNDACION)) {
            throw new AccesoDenegadoException(
                    "Solo compradores y fundaciones pueden ver sus reservas");
        }

        return reservaRepository.buscarPorUsuarioId(usuario.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorRestaurante(String correoUsuario) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE) {
            throw new AccesoDenegadoException("Solo un restaurante puede consultar estas reservas");
        }
        var restaurante = restauranteRepository.buscarPorUsuarioId(usuario.getId());
        if (restaurante == null) {
            throw new AccesoDenegadoException("No se encontró el restaurante de esta cuenta");
        }
        return reservaRepository.buscarPorRestauranteId(restaurante.getId());
    }
}
