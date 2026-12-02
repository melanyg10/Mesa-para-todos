package com.example.demo.application.ports.in;

import com.example.demo.domain.Oferta;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CrearOfertaUseCase {

    Oferta crear(
            String correoUsuario,
            Long productoId,
            int cantidadInicial,
            String unidad,
            BigDecimal precioUnitario,
            LocalDateTime venceEn,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta);
}
