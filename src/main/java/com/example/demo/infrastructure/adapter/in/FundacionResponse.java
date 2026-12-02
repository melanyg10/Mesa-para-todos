package com.example.demo.infrastructure.adapter.in;

import com.example.demo.domain.Fundacion;

public class FundacionResponse {

    private final Long fundacionId;
    private final Long usuarioId;
    private final String nombreUsuario;
    private final String correo;
    private final String nombreFundacion;
    private final String direccion;
    private final String telefono;

    public FundacionResponse(Fundacion fundacion) {
        this.fundacionId = fundacion.getId();
        this.usuarioId = fundacion.getUsuario().getId();
        this.nombreUsuario = fundacion.getUsuario().getNombre();
        this.correo = fundacion.getUsuario().getCorreo();
        this.nombreFundacion = fundacion.getNombre();
        this.direccion = fundacion.getDireccion();
        this.telefono = fundacion.getTelefono();
    }

    public Long getFundacionId() {
        return fundacionId;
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

    public String getNombreFundacion() {
        return nombreFundacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }
}