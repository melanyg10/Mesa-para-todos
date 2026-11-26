package com.example.demo.application.ports.out;

import com.example.demo.domain.Restaurante;

public interface RestauranteRepositoryPort {

    Restaurante buscarPorId(Long id);

    Restaurante guardar(Restaurante restaurante);
}