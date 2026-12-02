package com.example.demo.infrastructure.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RestauranteRepository
        extends JpaRepository<RestauranteEntity, Long> {

    RestauranteEntity findByUsuario_Id(Long usuarioId);
}
