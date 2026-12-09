package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.GestionarReservaUseCase;
import com.example.demo.application.ports.in.ListarReservasUseCase;
import com.example.demo.domain.Reserva;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.core.Authentication;

@Controller
@ResponseBody
@RequestMapping("/api/reservas")
public class ReservaController {

        private final GestionarReservaUseCase gestionarReservaUseCase;
        private final ListarReservasUseCase listarReservasUseCase;

        public ReservaController(
                        GestionarReservaUseCase gestionarReservaUseCase,
                        ListarReservasUseCase listarReservasUseCase) {
                this.gestionarReservaUseCase = gestionarReservaUseCase;
                this.listarReservasUseCase = listarReservasUseCase;
        }

        @GetMapping("/mis-reservas")
        public List<ReservaResponse> listarPorUsuario(
                        Authentication autenticacion) {
                return listarReservasUseCase.listarPorUsuario(
                                autenticacion.getName())
                                .stream()
                                .map(ReservaResponse::desde)
                                .collect(Collectors.toList());
        }

        @GetMapping("/restaurante")
        public List<ReservaResponse> listarPorRestaurante(Authentication autenticacion) {
                return listarReservasUseCase.listarPorRestaurante(autenticacion.getName())
                                .stream().map(ReservaResponse::desde).collect(Collectors.toList());
        }

        @PostMapping("/{reservaId}/cancelar")
        public ReservaResponse cancelar(
                        @PathVariable("reservaId") Long reservaId,
                        Authentication autenticacion) {
                LocalDateTime ahora = LocalDateTime.now(
                                ZoneId.of("America/Bogota"));

                Reserva reserva = gestionarReservaUseCase.cancelar(
                                reservaId,
                                autenticacion.getName(),
                                ahora);

                return ReservaResponse.desde(reserva);
        }

        @PostMapping("/{reservaId}/expirar")
        public ReservaResponse expirar(
                        @PathVariable("reservaId") Long reservaId,
                        Authentication autenticacion) {
                LocalDateTime ahora = LocalDateTime.now(
                                ZoneId.of("America/Bogota"));

                Reserva reserva = gestionarReservaUseCase.expirar(
                                reservaId,
                                autenticacion.getName(),
                                ahora);

                return ReservaResponse.desde(reserva);
        }

        @PostMapping("/{reservaId}/entregar")
        public ReservaResponse marcarComoEntregada(
                        @PathVariable("reservaId") Long reservaId,
                        Authentication autenticacion) {
                Reserva reserva = gestionarReservaUseCase
                                .marcarComoEntregada(
                                                reservaId,
                                                autenticacion.getName());

                return ReservaResponse.desde(reserva);
        }

        @PostMapping("/{reservaId}/recibida")
        public ReservaResponse marcarComoRecibida(
                        @PathVariable("reservaId") Long reservaId,
                        Authentication autenticacion) {
                Reserva reserva = gestionarReservaUseCase.marcarComoRecibida(
                                reservaId,
                                autenticacion.getName());

                return ReservaResponse.desde(reserva);
        }

}
