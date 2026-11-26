package com.example.demo.application.service;

import com.example.demo.application.ports.in.GestionarReservaUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.ReservaRepositoryPort;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Reserva;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service 
public class GestionarReservaService implements GestionarReservaUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final ReservaRepositoryPort reservaRepository;

    public GestionarReservaService(
            OfertaRepositoryPort ofertaRepository,
            ReservaRepositoryPort reservaRepository) {
        this.ofertaRepository = ofertaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional 
    public Reserva cancelar(Long reservaId, LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException("La fecha actual es obligatoria");
        }

        Reserva reserva = reservaRepository.buscarPorId(reservaId);
        if (reserva == null) {
            throw new IllegalArgumentException("No se encontró la reserva");
        }

        if (!ahora.isBefore(reserva.getExpiraEn())) {
            throw new IllegalStateException(
                    "La reserva ya venció; debe expirar");
        }

        Oferta oferta = reserva.getOferta();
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
    public Reserva expirar(Long reservaId, LocalDateTime ahora) {

        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        Reserva reserva = reservaRepository.buscarPorId(reservaId);
        if (reserva == null) {
            throw new IllegalArgumentException("No se encontró la reserva");
        }

        Oferta oferta = reserva.getOferta();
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
}