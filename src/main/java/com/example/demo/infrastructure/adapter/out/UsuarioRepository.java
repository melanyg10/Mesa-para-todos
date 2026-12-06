package com.example.demo.infrastructure.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository
        extends JpaRepository<UsuarioEntity, Long> {

    UsuarioEntity findByCorreo(String correo);
}
