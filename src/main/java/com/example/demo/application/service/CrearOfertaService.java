package com.example.demo.application.service;

import com.example.demo.application.ports.in.CrearOfertaUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.ProductoRepositoryPort;
import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Producto;
import com.example.demo.domain.Restaurante;
import com.example.demo.domain.Usuario;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrearOfertaService implements CrearOfertaUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final RestauranteRepositoryPort restauranteRepository;
    private final ProductoRepositoryPort productoRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public CrearOfertaService(
            OfertaRepositoryPort ofertaRepository,
            RestauranteRepositoryPort restauranteRepository,
            ProductoRepositoryPort productoRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.ofertaRepository = ofertaRepository;
        this.restauranteRepository = restauranteRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Oferta crear(
            String correoUsuario,
            Long productoId,
            int cantidadInicial,
            String unidad,
            BigDecimal precioUnitario,
            LocalDateTime venceEn,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE) {
            throw new AccesoDenegadoException(
                    "Solo un restaurante puede crear ofertas");
        }

        if (productoId == null) {
            throw new IllegalArgumentException(
                    "El ID del producto es obligatorio");
        }

        Restaurante restaurante = restauranteRepository
                .buscarPorUsuarioId(usuario.getId());

        if (restaurante == null) {
            throw new AccesoDenegadoException(
                    "La cuenta no tiene un restaurante asociado");
        }

        Producto producto = productoRepository.buscarPorId(productoId);

        if (producto == null) {
            throw new IllegalArgumentException(
                    "No se encontró el producto");
        }

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Bogota"));
        if (venceEn == null || !venceEn.isAfter(ahora)) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento debe ser futura");
        }
        if (recogidaHasta == null || !recogidaHasta.isAfter(ahora)) {
            throw new IllegalArgumentException(
                    "La fecha final de recogida debe ser futura");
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
