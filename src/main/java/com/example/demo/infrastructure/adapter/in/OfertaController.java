package com.example.demo.infrastructure.adapter.in;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.demo.application.ports.in.ListarOfertasUseCase;
import com.example.demo.application.ports.in.PublicarOfertaUseCase;
import com.example.demo.application.ports.in.ReservarUseCase;
import com.example.demo.domain.Reserva;
import com.example.demo.domain.Oferta;
import com.example.demo.application.ports.in.CrearOfertaUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.example.demo.application.ports.in.RetirarOfertaUseCase;
import org.springframework.security.core.Authentication;

@Controller
@ResponseBody
@RequestMapping("/api/ofertas")
public class OfertaController {

    private final ListarOfertasUseCase listarOfertasUseCase;
    private final CrearOfertaUseCase crearOfertaUseCase;
    private final PublicarOfertaUseCase publicarOfertaUseCase;
    private final ReservarUseCase reservarUseCase;
    private final RetirarOfertaUseCase retirarOfertaUseCase;

    public OfertaController(
            ListarOfertasUseCase listarOfertasUseCase,
            CrearOfertaUseCase crearOfertaUseCase,
            PublicarOfertaUseCase publicarOfertaUseCase,
            ReservarUseCase reservarUseCase,
            RetirarOfertaUseCase retirarOfertaUseCase) {
        this.listarOfertasUseCase = listarOfertasUseCase;
        this.crearOfertaUseCase = crearOfertaUseCase;
        this.publicarOfertaUseCase = publicarOfertaUseCase;
        this.reservarUseCase = reservarUseCase;
        this.retirarOfertaUseCase = retirarOfertaUseCase;
    }

    @GetMapping("/disponibles")
    public List<OfertaMapaResponse> listarDisponibles() {
        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Bogota"));

        List<Oferta> ofertas = listarOfertasUseCase.listar(ahora);
        List<OfertaMapaResponse> respuestas = new ArrayList<>();

        for (Oferta oferta : ofertas) {
            respuestas.add(OfertaMapaResponse.desde(oferta));
        }

        return respuestas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfertaMapaResponse crear(
            @Valid @RequestBody CrearOfertaRequest request,
            Authentication autenticacion) {
        Oferta oferta = crearOfertaUseCase.crear(
                autenticacion.getName(),
                request.getProductoId(),
                request.getCantidadInicial(),
                request.getUnidad(),
                request.getPrecioUnitario(),
                request.getVenceEn(),
                request.getRecogidaDesde(),
                request.getRecogidaHasta());

        return OfertaMapaResponse.desde(oferta);
    }

    @PostMapping("/{id}/publicar")
    public OfertaMapaResponse publicar(
            @PathVariable Long id,
            Authentication autenticacion) {
        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Bogota"));

        Oferta oferta = publicarOfertaUseCase.publicar(
                id,
                autenticacion.getName(),
                ahora);

        return OfertaMapaResponse.desde(oferta);
    }

    @PostMapping("/{ofertaId}/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse reservar(
            @PathVariable("ofertaId") Long ofertaId,
            @Valid @RequestBody CrearReservaRequest request,
            Authentication autenticacion) {

        Reserva reserva = reservarUseCase.reservar(
                ofertaId,
                autenticacion.getName(),
                request.getCantidad());

        return ReservaResponse.desde(reserva);
    }

    @PostMapping("/{id}/retirar")
    public OfertaMapaResponse retirar(
            @PathVariable Long id,
            Authentication autenticacion) {
        Oferta oferta = retirarOfertaUseCase.retirar(
                id,
                autenticacion.getName());
        return OfertaMapaResponse.desde(oferta);
    }

    @GetMapping("/restaurante/{restauranteId}")
    public List<OfertaMapaResponse> listarPorRestaurante(
            @PathVariable("restauranteId") Long restauranteId,
            Authentication autenticacion) {
        return listarOfertasUseCase.listarPorRestaurante(
                restauranteId,
                autenticacion.getName())
                .stream()
                .map(OfertaMapaResponse::desde)
                .collect(Collectors.toList());
    }

    @GetMapping("/mis-ofertas")
    public List<OfertaMapaResponse> listarMisOfertas(Authentication autenticacion) {
        return listarOfertasUseCase.listarPorUsuario(autenticacion.getName())
                .stream().map(OfertaMapaResponse::desde).collect(Collectors.toList());
    }
}
