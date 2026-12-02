package com.example.demo.infrastructure.adapter.out;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository
        extends JpaRepository<ReservaEntity, Long> {

    List<ReservaEntity> findByUsuario_IdOrderByCreadaEnDesc(Long usuarioId);
}