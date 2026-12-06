package com.example.demo.application.ports.in;

import com.example.demo.domain.Restaurante;

public interface GestionarDireccionRestauranteUseCase {

    Restaurante obtenerPorUsuario(String correoUsuario);

    Restaurante actualizarDireccion(
            String correoUsuario,
            String direccion,
            boolean aceptaUsoDireccion);
}
