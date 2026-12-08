package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.GestionarPerfilUseCase;
import com.example.demo.domain.Perfil;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final GestionarPerfilUseCase gestionarPerfil;

    public PerfilController(GestionarPerfilUseCase gestionarPerfil) {
        this.gestionarPerfil = gestionarPerfil;
    }

    @GetMapping
    public PerfilResponse consultar(Authentication autenticacion) {
        return new PerfilResponse(gestionarPerfil.consultar(autenticacion.getName()));
    }

    @PutMapping
    public PerfilResponse actualizar(
            @Valid @RequestBody ActualizarPerfilRequest request,
            Authentication autenticacion) {
        Perfil perfil = gestionarPerfil.actualizar(
                autenticacion.getName(),
                request.getNombre(),
                request.getTelefono(),
                request.getNombreOrganizacion(),
                request.getDireccion(),
                request.isAceptaUsoDireccion());
        return new PerfilResponse(perfil);
    }
}
