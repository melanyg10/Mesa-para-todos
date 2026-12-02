package com.example.demo.application.ports.in;

import com.example.demo.domain.Fundacion;

public interface RegistrarFundacionUseCase {

    Fundacion registrar(
            String nombreUsuario,
            String correo,
            String contrasena,
            String nombreFundacion,
            String direccion,
            String telefono);
}