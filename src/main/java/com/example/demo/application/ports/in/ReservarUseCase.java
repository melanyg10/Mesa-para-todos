package com.example.demo.application.ports.in;

import com.example.demo.domain.Reserva;


public interface ReservarUseCase {

    Reserva reservar(
            Long ofertaId,
            Long usuarioId,
            int cantidad);
}