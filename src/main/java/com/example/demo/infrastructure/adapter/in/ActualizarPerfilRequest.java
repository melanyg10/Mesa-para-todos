package com.example.demo.infrastructure.adapter.in;

import jakarta.validation.constraints.Size;

public class ActualizarPerfilRequest {

    @Size(max = 120)
    private String nombre;

    @Size(max = 30)
    private String telefono;

    @Size(max = 150)
    private String nombreOrganizacion;

    @Size(max = 250)
    private String direccion;

    private boolean aceptaUsoDireccion;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getNombreOrganizacion() { return nombreOrganizacion; }
    public void setNombreOrganizacion(String nombreOrganizacion) { this.nombreOrganizacion = nombreOrganizacion; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public boolean isAceptaUsoDireccion() { return aceptaUsoDireccion; }
    public void setAceptaUsoDireccion(boolean aceptaUsoDireccion) { this.aceptaUsoDireccion = aceptaUsoDireccion; }
}
