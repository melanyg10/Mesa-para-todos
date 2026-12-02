package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.RegistrarCompradorUseCase;
import com.example.demo.domain.Usuario;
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
@RequestMapping("/api/compradores")
public class CompradorController {

    private final RegistrarCompradorUseCase registrarCompradorUseCase;

    public CompradorController(
            RegistrarCompradorUseCase registrarCompradorUseCase) {
        this.registrarCompradorUseCase = registrarCompradorUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompradorResponse registrar(
            @Valid @RequestBody RegistrarCompradorRequest request) {
        Usuario comprador = registrarCompradorUseCase.registrar(
                request.getNombre(),
                request.getCorreo(),
                request.getContrasena());

        return new CompradorResponse(comprador);
    }
}