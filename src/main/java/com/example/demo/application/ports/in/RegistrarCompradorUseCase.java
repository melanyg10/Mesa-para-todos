package com.example.demo.application.ports.in;

import com.example.demo.domain.Usuario;

public interface RegistrarCompradorUseCase {

    Usuario registrar(String nombre, String correo, String contrasena);
}