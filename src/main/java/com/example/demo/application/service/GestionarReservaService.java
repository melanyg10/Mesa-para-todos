package com.example.demo.application.service;

import com.example.demo.application.ports.in.GestionarReservaUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.ReservaRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Reserva;
import com.example.demo.domain.Usuario;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GestionarReservaService implements GestionarReservaUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final ReservaRepositoryPort reservaRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public GestionarReservaService(
            OfertaRepositoryPort ofertaRepository,
            ReservaRepositoryPort reservaRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.ofertaRepository = ofertaRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Reserva cancelar(
            Long reservaId,
            String correoUsuario,
            LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException("La fecha actual es obligatoria");
        }

        Reserva reserva = reservaRepository.buscarPorId(reservaId);
        if (reserva == null) {
            throw new IllegalArgumentException("No se encontró la reserva");
        }

        Usuario usuario = obtenerUsuarioActivo(correoUsuario);
        verificarEsPropietarioDeReserva(reserva, usuario);

        if (!ahora.isBefore(reserva.getExpiraEn())) {
            throw new IllegalStateException(
                    "La reserva ya venció; debe expirar");
        }

        Oferta oferta = ofertaRepository.buscarPorIdParaReservar(
                reserva.getOferta().getId());
        if (oferta == null) {
            throw new IllegalStateException(
                    "La reserva no tiene una oferta asociada");
        }

        reserva.cancelar();
        oferta.liberar(reserva.getCantidad(), ahora);

        ofertaRepository.guardar(oferta);
        reservaRepository.guardar(reserva);

        return reserva;
    }

    @Override
    @Transactional
    public Reserva expirar(
            Long reservaId,
            String correoUsuario,
            LocalDateTime ahora) {

        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        Reserva reserva = reservaRepository.buscarPorId(reservaId);
        if (reserva == null) {
            throw new IllegalArgumentException("No se encontró la reserva");
        }

        Usuario usuario = obtenerUsuarioActivo(correoUsuario);
        verificarEsPropietarioDeReserva(reserva, usuario);

        Oferta oferta = ofertaRepository.buscarPorIdParaReservar(
                reserva.getOferta().getId());
        if (oferta == null) {
            throw new IllegalStateException(
                    "La reserva no tiene una oferta asociada");
        }

        reserva.expirar(ahora);
        oferta.liberar(reserva.getCantidad(), ahora);

        ofertaRepository.guardar(oferta);
        reservaRepository.guardar(reserva);

        return reserva;
    }

    @Override
    @Transactional
    public void expirarVencidas(LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException("La fecha actual es obligatoria");
        }

        for (Long reservaId : reservaRepository.buscarIdsConfirmadasVencidas(ahora)) {
            Reserva reserva = reservaRepository.buscarPorId(reservaId);
            Oferta oferta = ofertaRepository.buscarPorIdParaReservar(
                    reserva.getOferta().getId());
            reserva.expirar(ahora);
            oferta.liberar(reserva.getCantidad(), ahora);

            ofertaRepository.guardar(oferta);
            reservaRepository.guardar(reserva);
        }
    }

    @Override
    @Transactional
    public Reserva marcarComoEntregada(
            Long reservaId,
            String correoUsuario) {
        Reserva reserva = reservaRepository.buscarPorId(reservaId);

        if (reserva == null) {
            throw new IllegalArgumentException("No se encontró la reserva");
        }

        Usuario usuario = obtenerUsuarioActivo(correoUsuario);
        if (usuario.getRol() != Usuario.Rol.RESTAURANTE
                || !reserva.getOferta().getRestaurante().getUsuario().getId()
                        .equals(usuario.getId())) {
            throw new AccesoDenegadoException(
                    "Solo el restaurante dueño puede marcar la reserva como entregada");
        }

        reserva.marcarComoEntregada();
        return reservaRepository.guardar(reserva);
    }

    @Override
    @Transactional
    public Reserva marcarComoRecibida(
            Long reservaId,
            String correoUsuario) {
        Reserva reserva = reservaRepository.buscarPorId(reservaId);

        if (reserva == null) {
            throw new IllegalArgumentException("No se encontró la reserva");
        }

        Usuario usuario = obtenerUsuarioActivo(correoUsuario);
        verificarEsPropietarioDeReserva(reserva, usuario);
        if (usuario.getRol() != Usuario.Rol.COMPRADOR
                && usuario.getRol() != Usuario.Rol.FUNDACION) {
            throw new AccesoDenegadoException(
                    "Solo el comprador o la fundación dueña pueden confirmar la recepción");
        }

        reserva.marcarComoRecibida();
        return reservaRepository.guardar(reserva);
    }

    private Usuario obtenerUsuarioActivo(String correoUsuario) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()) {
            throw new AccesoDenegadoException(
                    "La cuenta no está disponible para esta acción");
        }
        return usuario;
    }

    private void verificarEsPropietarioDeReserva(
            Reserva reserva,
            Usuario usuario) {
        if (!reserva.getUsuario().getId().equals(usuario.getId())) {
            throw new AccesoDenegadoException(
                    "Solo puedes gestionar tus propias reservas");
        }
    }
}
