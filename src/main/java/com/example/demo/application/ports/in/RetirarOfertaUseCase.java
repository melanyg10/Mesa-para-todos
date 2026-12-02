package com.example.demo.application.ports.in;

import com.example.demo.domain.Oferta;

public interface RetirarOfertaUseCase {

    Oferta retirar(Long ofertaId, String correoUsuario);
}
