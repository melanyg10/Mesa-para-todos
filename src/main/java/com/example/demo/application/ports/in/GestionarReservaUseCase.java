package com.example.demo.application.ports.in;


import com.example.demo.domain.Reserva;
import java.time.LocalDateTime;

public interface GestionarReservaUseCase {

     Reserva cancelar(Long reservaId, LocalDateTime ahora);

     Reserva expirar(Long reservaId, LocalDateTime ahora);
    
}
