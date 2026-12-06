package com.example.demo.application.ports.in;

import com.example.demo.domain.Reserva;
import java.util.List;

public interface ListarReservasUseCase {

    List<Reserva> listarPorUsuario(String correoUsuario);

    List<Reserva> listarPorRestaurante(String correoUsuario);
}
