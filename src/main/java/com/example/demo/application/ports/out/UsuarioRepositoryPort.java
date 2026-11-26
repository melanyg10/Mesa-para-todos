package com.example.demo.application.ports.out;

import com.example.demo.domain.Usuario;

public interface UsuarioRepositoryPort {

    Usuario buscarPorId(Long id);

    Usuario guardar(Usuario usuario);
}