package com.example.demo.application.ports.in;

import com.example.demo.domain.Perfil;

public interface GestionarPerfilUseCase {

    Perfil consultar(String correoUsuario);

    Perfil actualizar(
            String correoUsuario,
            String nombre,
            String telefono,
            String nombreOrganizacion,
            String direccion,
            boolean aceptaUsoDireccion);
}
