package com.example.demo.infrastructure.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FundacionRepository
        extends JpaRepository<FundacionEntity, Long> {

    FundacionEntity findByUsuario_Id(Long usuarioId);
}
