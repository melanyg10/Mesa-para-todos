package com.example.demo.application.ports.out;
import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.domain.Oferta;

public interface OfertaRepositoryPort {

    Oferta buscarPorId(Long id);

    Oferta buscarPorIdParaReservar(Long id);

    Oferta guardar(Oferta oferta);

    List<Oferta> buscarDisponibles(LocalDateTime ahora);

    List<Oferta> buscarPublicadasVencidas(LocalDateTime ahora);

    List<Oferta> buscarPorRestauranteId(Long restauranteId);
}
    

