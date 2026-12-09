package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Producto;
import com.example.demo.domain.Restaurante;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class OfertaAdapter implements OfertaRepositoryPort {

        private final OfertaRepository ofertaRepository;
        private final RestauranteRepository restauranteRepository;
        private final ProductoRepository productoRepository;

        public OfertaAdapter(
                        OfertaRepository ofertaRepository,
                        RestauranteRepository restauranteRepository,
                        ProductoRepository productoRepository) {
                this.ofertaRepository = ofertaRepository;
                this.restauranteRepository = restauranteRepository;
                this.productoRepository = productoRepository;
        }

        @Override
        @Transactional(readOnly = true)
        public Oferta buscarPorId(Long id) {
                OfertaEntity entidad = ofertaRepository.findById(id).orElse(null);

                if (entidad == null) {
                        return null;
                }

                return convertirADominio(entidad);
        }

        @Override
        @Transactional
        public Oferta buscarPorIdParaReservar(Long id) {
                OfertaEntity entidad = ofertaRepository.findByIdForUpdate(id).orElse(null);
                return entidad == null ? null : convertirADominio(entidad);
        }

        @Override
        @Transactional
        public Oferta guardar(Oferta oferta) {
                RestauranteEntity restaurante = restauranteRepository
                                .findById(oferta.getRestaurante().getId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "No se encontró el restaurante"));

                ProductoEntity producto = productoRepository
                                .findById(oferta.getProducto().getId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "No se encontró el producto"));

                OfertaEntity entidad = new OfertaEntity(
                                oferta.getId(),
                                restaurante,
                                producto,
                                oferta.getCantidadInicial(),
                                oferta.getCantidadDisponible(),
                                oferta.getUnidad(),
                                oferta.getPrecioUnitario(),
                                oferta.getVenceEn(),
                                oferta.getRecogidaDesde(),
                                oferta.getRecogidaHasta(),
                                oferta.getEstado());

                OfertaEntity guardada = ofertaRepository.save(entidad);
                return convertirADominio(guardada);
        }

        @Override
        @Transactional(readOnly = true)
        public List<Oferta> buscarDisponibles(LocalDateTime ahora) {
                if (ahora == null) {
                        throw new IllegalArgumentException(
                                        "La fecha actual es obligatoria");
                }

                List<OfertaEntity> entidades = ofertaRepository
                                .findByEstadoAndCantidadDisponibleGreaterThanAndVenceEnAfterAndRecogidaHastaAfter(
                                                Oferta.Estado.PUBLICADA,
                                                0,
                                                ahora,
                                                ahora);

                List<Oferta> ofertas = new ArrayList<>();

                for (OfertaEntity entidad : entidades) {
                        ofertas.add(convertirADominio(entidad));
                }

                return ofertas;

        }

        @Override
        @Transactional(readOnly = true)
        public List<Oferta> buscarPublicadasVencidas(LocalDateTime ahora) {
                if (ahora == null) {
                        throw new IllegalArgumentException(
                                        "La fecha actual es obligatoria");
                }

                return ofertaRepository
                                .findByEstadoInAndVenceEnLessThanEqualOrderByVenceEnAsc(
                                                List.of(Oferta.Estado.PUBLICADA, Oferta.Estado.AGOTADA),
                                                ahora)
                                .stream()
                                .map(this::convertirADominio)
                                .collect(Collectors.toList());
        }

        private Oferta convertirADominio(OfertaEntity entidad) {
                RestauranteEntity restauranteEntidad = entidad.getRestaurante();
                UsuarioEntity usuarioEntidad = restauranteEntidad.getUsuario();

                Usuario usuario = new Usuario(
                                usuarioEntidad.getId(),
                                usuarioEntidad.getNombre(),
                                usuarioEntidad.getCorreo(),
                                usuarioEntidad.getPasswordHash(),
                                usuarioEntidad.getRol(),
                                usuarioEntidad.isActivo());

                Restaurante restaurante = new Restaurante(
                                restauranteEntidad.getId(),
                                usuario,
                                restauranteEntidad.getNombre(),
                                restauranteEntidad.getDireccion(),
                                restauranteEntidad.getTelefono(),
                                restauranteEntidad.getLatitud(),
                                restauranteEntidad.getLongitud());

                ProductoEntity productoEntidad = entidad.getProducto();

                Producto producto = new Producto(
                                productoEntidad.getId(),
                                productoEntidad.getNombre(),
                                productoEntidad.getCategoria(),
                                productoEntidad.getDescripcion());

                return new Oferta(
                                entidad.getId(),
                                restaurante,
                                producto,
                                entidad.getCantidadInicial(),
                                entidad.getCantidadDisponible(),
                                entidad.getUnidad(),
                                entidad.getPrecioUnitario(),
                                entidad.getVenceEn(),
                                entidad.getRecogidaDesde(),
                                entidad.getRecogidaHasta(),
                                entidad.getEstado());
        }

        @Override
        @Transactional(readOnly = true)
        public List<Oferta> buscarPorRestauranteId(Long restauranteId) {
                return ofertaRepository
                                .findByRestaurante_IdOrderByIdDesc(restauranteId)
                                .stream()
                                .map(this::convertirADominio)
                                .collect(Collectors.toList());
        }
}
