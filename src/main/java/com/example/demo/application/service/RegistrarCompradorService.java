package com.example.demo.application.service;

import com.example.demo.application.ports.in.RegistrarCompradorUseCase;
import com.example.demo.application.ports.out.PasswordHasherPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarCompradorService implements RegistrarCompradorUseCase {

    private final PasswordHasherPort passwordHasher;
    private final UsuarioRepositoryPort usuarioRepository;

    public RegistrarCompradorService(
            PasswordHasherPort passwordHasher,
            UsuarioRepositoryPort usuarioRepository) {
        this.passwordHasher = passwordHasher;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Usuario registrar(String nombre, String correo, String contrasena) {
        String passwordHash = passwordHasher.hash(contrasena);

        Usuario comprador = new Usuario(
                nombre,
                correo,
                passwordHash,
                Usuario.Rol.COMPRADOR);

        return usuarioRepository.guardar(comprador);
    }
}