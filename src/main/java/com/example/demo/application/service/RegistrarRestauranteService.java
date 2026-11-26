package com.example.demo.application.service;

import com.example.demo.application.ports.in.RegistrarRestauranteUseCase;
import com.example.demo.application.ports.out.PasswordHasherPort;
import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Restaurante;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class RegistrarRestauranteService
        implements RegistrarRestauranteUseCase {

    private final PasswordHasherPort passwordHasher;
    private final UsuarioRepositoryPort usuarioRepository;
    private final RestauranteRepositoryPort restauranteRepository;

    public RegistrarRestauranteService(
            PasswordHasherPort passwordHasher,
            UsuarioRepositoryPort usuarioRepository,
            RestauranteRepositoryPort restauranteRepository) {
        this.passwordHasher = passwordHasher;
        this.usuarioRepository = usuarioRepository;
        this.restauranteRepository = restauranteRepository;
    }

    @Override
    @Transactional
    public Restaurante registrar(
            String nombreUsuario,
            String correo,
            String contrasena,
            String nombreRestaurante,
            String direccion,
            String telefono,
            BigDecimal latitud,
            BigDecimal longitud) {
        String passwordHash = passwordHasher.hash(contrasena);

        Usuario usuario = new Usuario(
                nombreUsuario,
                correo,
                passwordHash,
                Usuario.Rol.RESTAURANTE);

        Usuario usuarioGuardado = usuarioRepository.guardar(usuario);

        Restaurante restaurante = new Restaurante(
                usuarioGuardado,
                nombreRestaurante,
                direccion,
                telefono,
                latitud,
                longitud);

        return restauranteRepository.guardar(restaurante);
    }
}