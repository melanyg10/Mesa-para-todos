package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.RegistrarRestauranteUseCase;
import com.example.demo.domain.Restaurante;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
@ResponseBody
@RequestMapping("/api/restaurantes")
public class RestauranteController {

    private final RegistrarRestauranteUseCase registrarRestauranteUseCase;

    public RestauranteController(
            RegistrarRestauranteUseCase registrarRestauranteUseCase) {
        this.registrarRestauranteUseCase = registrarRestauranteUseCase;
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
                request.getTelefono(),
                request.getLatitud(),
                request.getLongitud());

        return new RestauranteResponse(restaurante);
    }
}