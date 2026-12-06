package com.example.demo.application.ports.in;

import com.example.demo.domain.Usuario;

public interface IniciarSesionUseCase {

    Usuario iniciarSesion(String correo, String contrasena);
}
