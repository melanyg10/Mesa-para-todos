package com.example.demo.application.ports.in;

import com.example.demo.domain.Restaurante;

public interface RegistrarRestauranteUseCase {

    Restaurante registrar(
            String nombreUsuario,
            String correo,
            String contrasena,
            String nombreRestaurante,
            String direccion,
            String telefono);
}
