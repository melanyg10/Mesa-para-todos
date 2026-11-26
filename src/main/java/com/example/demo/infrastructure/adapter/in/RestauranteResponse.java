package com.example.demo.infrastructure.adapter.in;

import com.example.demo.domain.Restaurante;
import java.math.BigDecimal;

public class RestauranteResponse {

    private final Long restauranteId;
    private final Long usuarioId;
    private final String nombreUsuario;
    private final String correo;
    private final String nombreRestaurante;
    private final String direccion;
    private final String telefono;
    private final BigDecimal latitud;
    private final BigDecimal longitud;

    public RestauranteResponse(Restaurante restaurante) {
        this.restauranteId = restaurante.getId();
        this.usuarioId = restaurante.getUsuario().getId();
        this.nombreUsuario = restaurante.getUsuario().getNombre();
        this.correo = restaurante.getUsuario().getCorreo();
        this.nombreRestaurante = restaurante.getNombre();
        this.direccion = restaurante.getDireccion();
        this.telefono = restaurante.getTelefono();
        this.latitud = restaurante.getLatitud();
        this.longitud = restaurante.getLongitud();
    }

    public Long getRestauranteId() {
        return restauranteId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombreRestaurante() {
        return nombreRestaurante;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }
}