package com.example.demo.application.ports.out;

import com.example.demo.domain.Reserva;
import java.util.List;
import java.time.LocalDateTime;

public interface ReservaRepositoryPort {

    Reserva buscarPorId(Long id);

    List<Reserva> buscarPorUsuarioId(Long usuarioId);

    List<Reserva> buscarPorRestauranteId(Long restauranteId);

    List<Long> buscarIdsConfirmadasVencidas(LocalDateTime hasta);

    Reserva guardar(Reserva reserva);
}
