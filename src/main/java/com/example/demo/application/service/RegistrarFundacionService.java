package com.example.demo.application.service;

import com.example.demo.application.ports.in.RegistrarFundacionUseCase;
import com.example.demo.application.ports.out.FundacionRepositoryPort;
import com.example.demo.application.ports.out.PasswordHasherPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Fundacion;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarFundacionService
        implements RegistrarFundacionUseCase {

    private final PasswordHasherPort passwordHasher;
    private final UsuarioRepositoryPort usuarioRepository;
    private final FundacionRepositoryPort fundacionRepository;

    public RegistrarFundacionService(
            PasswordHasherPort passwordHasher,
            UsuarioRepositoryPort usuarioRepository,
            FundacionRepositoryPort fundacionRepository) {
        this.passwordHasher = passwordHasher;
        this.usuarioRepository = usuarioRepository;
        this.fundacionRepository = fundacionRepository;
    }

    @Override
    @Transactional
    public Fundacion registrar(
            String nombreUsuario,
            String correo,
            String contrasena,
            String nombreFundacion,
            String direccion,
            String telefono) {
        String passwordHash = passwordHasher.hash(contrasena);

        Usuario usuario = new Usuario(
                nombreUsuario,
                correo,
                passwordHash,
                Usuario.Rol.FUNDACION);

        Usuario usuarioGuardado = usuarioRepository.guardar(usuario);

        Fundacion fundacion = new Fundacion(
                usuarioGuardado,
                nombreFundacion,
                direccion,
                telefono);

        return fundacionRepository.guardar(fundacion);
    }
}