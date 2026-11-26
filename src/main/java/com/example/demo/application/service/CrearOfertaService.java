package com.example.demo.application.service;

import com.example.demo.application.ports.in.CrearOfertaUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Producto;
import com.example.demo.domain.Restaurante;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrearOfertaService implements CrearOfertaUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final RestauranteRepositoryPort restauranteRepository;
    private final ProductoRepositoryPort productoRepository;

    public CrearOfertaService(
            OfertaRepositoryPort ofertaRepository,
            RestauranteRepositoryPort restauranteRepository,
            ProductoRepositoryPort productoRepository) {
        this.ofertaRepository = ofertaRepository;
        this.restauranteRepository = restauranteRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional
    public Oferta crear(
            Long restauranteId,
            Long productoId,
            int cantidadInicial,
            String unidad,
            BigDecimal precioUnitario,
            LocalDateTime venceEn,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta) {
        if (restauranteId == null) {
            throw new IllegalArgumentException(
                    "El ID del restaurante es obligatorio");
        }

        if (productoId == null) {
            throw new IllegalArgumentException(
                    "El ID del producto es obligatorio");
        }

        Restaurante restaurante =
                restauranteRepository.buscarPorId(restauranteId);

        if (restaurante == null) {
            throw new IllegalArgumentException(
                    "No se encontró el restaurante");
        }

        Producto producto = productoRepository.buscarPorId(productoId);

        if (producto == null) {
            throw new IllegalArgumentException(
                    "No se encontró el producto");
        }

        Oferta oferta = new Oferta(
                restaurante,
                producto,
                cantidadInicial,
                unidad,
                precioUnitario,
                venceEn,
                recogidaDesde,
                recogidaHasta);

        return ofertaRepository.guardar(oferta);
    }
}