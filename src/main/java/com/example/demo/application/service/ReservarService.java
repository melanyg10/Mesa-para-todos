package com.example.demo.application.service;

import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Usuario;
import com.example.demo.application.ports.in.ReservarUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.ReservaRepositoryPort;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Reserva;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.ZoneId;

@Service
public class ReservarService implements ReservarUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final ReservaRepositoryPort reservaRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public ReservarService(
            OfertaRepositoryPort ofertaRepository,
            ReservaRepositoryPort reservaRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.ofertaRepository = ofertaRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Reserva reservar(
            Long ofertaId,
            String correoUsuario,
            int cantidad) {
        Oferta oferta = ofertaRepository.buscarPorIdParaReservar(ofertaId);

        if (oferta == null) {
            throw new IllegalArgumentException("No se encontró la oferta");
        }

        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);

        if (usuario == null || !usuario.isActivo()
                || (usuario.getRol() != Usuario.Rol.COMPRADOR
                && usuario.getRol() != Usuario.Rol.FUNDACION)) {
            throw new AccesoDenegadoException(
                    "Solo compradores y fundaciones pueden reservar");
        }

        LocalDateTime creadaEn = LocalDateTime.now(
                ZoneId.of("America/Bogota"));
        LocalDateTime expiraEn = oferta.getRecogidaHasta();

        Reserva reserva = new Reserva(
                oferta,
                usuario,
                cantidad,
                creadaEn,
                expiraEn);

        oferta.reservar(cantidad, creadaEn);
        ofertaRepository.guardar(oferta);
        reserva = reservaRepository.guardar(reserva);
        return reserva;
    }
}
