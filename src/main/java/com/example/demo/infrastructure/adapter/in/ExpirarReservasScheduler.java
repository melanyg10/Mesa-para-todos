package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.GestionarReservaUseCase;
import com.example.demo.application.ports.in.ExpirarOfertasUseCase;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpirarReservasScheduler {

    private final GestionarReservaUseCase gestionarReservaUseCase;
    private final ExpirarOfertasUseCase expirarOfertasUseCase;

    public ExpirarReservasScheduler(
            GestionarReservaUseCase gestionarReservaUseCase,
            ExpirarOfertasUseCase expirarOfertasUseCase) {
        this.gestionarReservaUseCase = gestionarReservaUseCase;
        this.expirarOfertasUseCase = expirarOfertasUseCase;
    }

    @Scheduled(fixedDelayString = "${mesa.reservas.expiracion-intervalo-ms:60000}")
    public void expirarReservasVencidas() {
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Bogota"));
        gestionarReservaUseCase.expirarVencidas(ahora);
        expirarOfertasUseCase.expirarPublicadas(ahora);
    }
}
