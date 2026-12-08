package com.example.demo.application.ports.out;

import com.example.demo.domain.Fundacion;

public interface FundacionRepositoryPort {

    Fundacion buscarPorUsuarioId(Long usuarioId);

    Fundacion guardar(Fundacion fundacion);
}
