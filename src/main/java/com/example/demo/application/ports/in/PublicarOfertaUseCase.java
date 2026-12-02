package com.example.demo.application.ports.in;

import com.example.demo.domain.Oferta;
import java.time.LocalDateTime;

public interface PublicarOfertaUseCase {

    Oferta publicar(Long ofertaId, String correoUsuario, LocalDateTime ahora);
}
