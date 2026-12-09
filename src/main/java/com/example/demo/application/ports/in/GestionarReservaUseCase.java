package com.example.demo.application.ports.in;


import com.example.demo.domain.Reserva;
import java.time.LocalDateTime;

public interface GestionarReservaUseCase {

     Reserva cancelar(Long reservaId, String correoUsuario, LocalDateTime ahora);

     Reserva expirar(Long reservaId, String correoUsuario, LocalDateTime ahora);

     void expirarVencidas(LocalDateTime ahora);

     Reserva marcarComoEntregada(Long reservaId, String correoUsuario);

     Reserva marcarComoRecibida(Long reservaId, String correoUsuario);
    
}
