package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.RegistrarRestauranteUseCase;
import com.example.demo.application.ports.in.GestionarDireccionRestauranteUseCase;
import com.example.demo.domain.Restaurante;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.security.core.Authentication;

@Controller
@ResponseBody
@RequestMapping("/api/restaurantes")
public class RestauranteController {

    private final RegistrarRestauranteUseCase registrarRestauranteUseCase;
    private final GestionarDireccionRestauranteUseCase gestionarDireccionUseCase;

    public RestauranteController(
            RegistrarRestauranteUseCase registrarRestauranteUseCase,
            GestionarDireccionRestauranteUseCase gestionarDireccionUseCase) {
        this.registrarRestauranteUseCase = registrarRestauranteUseCase;
        this.gestionarDireccionUseCase = gestionarDireccionUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestauranteResponse registrar(
            @Valid @RequestBody RegistrarRestauranteRequest request) {
        Restaurante restaurante = registrarRestauranteUseCase.registrar(
                request.getNombreUsuario(),
                request.getCorreo(),
                request.getContrasena(),
                request.getNombreRestaurante(),
                request.getDireccion(),
                request.getTelefono());

        return new RestauranteResponse(restaurante);
    }

    @GetMapping("/mi-perfil")
    public RestauranteResponse obtenerMiPerfil(Authentication autenticacion) {
        return new RestauranteResponse(
                gestionarDireccionUseCase.obtenerPorUsuario(autenticacion.getName()));
    }

    @PutMapping("/mi-direccion")
    public RestauranteResponse actualizarMiDireccion(
            @Valid @RequestBody ActualizarDireccionRestauranteRequest request,
            Authentication autenticacion) {
        Restaurante restaurante = gestionarDireccionUseCase.actualizarDireccion(
                autenticacion.getName(),
                request.getDireccion(),
                request.isAceptaUsoDireccion());
        return new RestauranteResponse(restaurante);
    }
}
