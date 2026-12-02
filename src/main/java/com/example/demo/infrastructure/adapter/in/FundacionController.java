package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.RegistrarFundacionUseCase;
import com.example.demo.domain.Fundacion;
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
@RequestMapping("/api/fundaciones")
public class FundacionController {

    private final RegistrarFundacionUseCase registrarFundacionUseCase;

    public FundacionController(
            RegistrarFundacionUseCase registrarFundacionUseCase) {
        this.registrarFundacionUseCase = registrarFundacionUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FundacionResponse registrar(
            @Valid @RequestBody RegistrarFundacionRequest request) {
        Fundacion fundacion = registrarFundacionUseCase.registrar(
                request.getNombreUsuario(),
                request.getCorreo(),
                request.getContrasena(),
                request.getNombreFundacion(),
                request.getDireccion(),
                request.getTelefono());

        return new FundacionResponse(fundacion);
    }
}