package com.example.demo.application.ports.out;

import com.example.demo.domain.Fundacion;

public interface FundacionRepositoryPort {

    Fundacion guardar(Fundacion fundacion);
}