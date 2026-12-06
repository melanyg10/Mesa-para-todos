package com.example.demo.application.ports.in;

import com.example.demo.domain.Oferta;
import java.time.LocalDateTime;
import java.util.List;

public interface ListarOfertasUseCase {

    List<Oferta> listar(LocalDateTime ahora);

    List<Oferta> listarPorRestaurante(Long restauranteId, String correoUsuario);

    List<Oferta> listarPorUsuario(String correoUsuario);
    
}
