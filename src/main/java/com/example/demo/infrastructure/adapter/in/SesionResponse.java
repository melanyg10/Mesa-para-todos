package com.example.demo.infrastructure.adapter.in;

import com.example.demo.domain.Usuario;

public class SesionResponse {

    private final Long usuarioId;
    private final String nombre;
    private final String correo;
    private final Usuario.Rol rol;

    public SesionResponse(Usuario usuario) {
        this.usuarioId = usuario.getId();
        this.nombre = usuario.getNombre();
        this.correo = usuario.getCorreo();
        this.rol = usuario.getRol();
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public Usuario.Rol getRol() {
        return rol;
    }
}
