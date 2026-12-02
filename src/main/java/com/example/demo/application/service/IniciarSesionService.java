package com.example.demo.application.service;

import com.example.demo.application.ports.in.IniciarSesionUseCase;
import com.example.demo.application.ports.out.PasswordHasherPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.CredencialesInvalidasException;
import com.example.demo.domain.Usuario;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IniciarSesionService implements IniciarSesionUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final PasswordHasherPort passwordHasher;

    public IniciarSesionService(
            UsuarioRepositoryPort usuarioRepository,
            PasswordHasherPort passwordHasher) {
        this.usuarioRepository = usuarioRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario iniciarSesion(String correo, String contrasena) {
        if (correo == null || correo.isBlank()
                || contrasena == null || contrasena.isBlank()) {
            throw new CredencialesInvalidasException();
        }

        Usuario usuario = usuarioRepository.buscarPorCorreo(
                correo.trim().toLowerCase(Locale.ROOT));

        if (usuario == null
                || !usuario.isActivo()
                || !passwordHasher.coincide(
                        contrasena,
                        usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }

        return usuario;
    }
}
