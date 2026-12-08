package com.example.demo.infrastructure.adapter.in;

import com.example.demo.domain.Perfil;
import com.example.demo.domain.Usuario;

public class PerfilResponse {

    private final String nombre;
    private final String correo;
    private final Usuario.Rol rol;
    private final String telefono;
    private final String nombreOrganizacion;
    private final String direccion;

    public PerfilResponse(Perfil perfil) {
        this.nombre = perfil.nombre();
        this.correo = perfil.correo();
        this.rol = perfil.rol();
        this.telefono = perfil.telefono();
        this.nombreOrganizacion = perfil.nombreOrganizacion();
        this.direccion = perfil.direccion();
    }

    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public Usuario.Rol getRol() { return rol; }
    public String getTelefono() { return telefono; }
    public String getNombreOrganizacion() { return nombreOrganizacion; }
    public String getDireccion() { return direccion; }
}
