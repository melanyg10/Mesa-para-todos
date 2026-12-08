package com.example.demo.domain;

public record Perfil(
        String nombre,
        String correo,
        Usuario.Rol rol,
        String telefono,
        String nombreOrganizacion,
        String direccion) {
}
