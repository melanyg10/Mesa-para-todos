package com.example.demo.application.ports.out;


import com.example.demo.domain.Reserva;

public interface ReservaRepositoryPort {

    Reserva buscarPorId(Long id);

    Reserva guardar(Reserva reserva);

}
    

