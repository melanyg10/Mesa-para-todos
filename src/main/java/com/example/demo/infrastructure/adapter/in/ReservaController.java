package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.GestionarReservaUseCase;
import com.example.demo.domain.Reserva;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@ResponseBody
@RequestMapping("/api/reservas")
public class ReservaController {

    private final GestionarReservaUseCase gestionarReservaUseCase;

    public ReservaController(
            GestionarReservaUseCase gestionarReservaUseCase) {
        this.gestionarReservaUseCase = gestionarReservaUseCase;
    }

    @PostMapping("/{reservaId}/cancelar")
    public ReservaResponse cancelar(
            @PathVariable("reservaId") Long reservaId) {
        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Bogota"));

        Reserva reserva = gestionarReservaUseCase.cancelar(
                reservaId,
                ahora);

        return ReservaResponse.desde(reserva);
    }
}