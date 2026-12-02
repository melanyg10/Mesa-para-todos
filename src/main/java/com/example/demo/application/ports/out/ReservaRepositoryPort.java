package com.example.demo.application.ports.out;

import com.example.demo.domain.Reserva;
import java.util.List;

public interface ReservaRepositoryPort {

    Reserva buscarPorId(Long id);

    List<Reserva> buscarPorUsuarioId(Long usuarioId);

    Reserva guardar(Reserva reserva);
}