package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.ReservaRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Reserva;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Repository
public class ReservaAdapter implements ReservaRepositoryPort {

        private final ReservaRepository reservaRepository;
        private final OfertaRepository ofertaJpaRepository;
        private final UsuarioRepository usuarioJpaRepository;
        private final OfertaRepositoryPort ofertaRepositoryPort;
        private final UsuarioRepositoryPort usuarioRepositoryPort;

        public ReservaAdapter(
                        ReservaRepository reservaRepository,
                        OfertaRepository ofertaJpaRepository,
                        UsuarioRepository usuarioJpaRepository,
                        OfertaRepositoryPort ofertaRepositoryPort,
                        UsuarioRepositoryPort usuarioRepositoryPort) {
                this.reservaRepository = reservaRepository;
                this.ofertaJpaRepository = ofertaJpaRepository;
                this.usuarioJpaRepository = usuarioJpaRepository;
                this.ofertaRepositoryPort = ofertaRepositoryPort;
                this.usuarioRepositoryPort = usuarioRepositoryPort;
        }

        @Override
    @Transactional
        public Reserva buscarPorId(Long id) {
                ReservaEntity entidad = reservaRepository.findByIdForUpdate(id).orElse(null);

                if (entidad == null) {
                        return null;
                }

                return convertirADominio(entidad);

        }

        @Override
        @Transactional
        public Reserva guardar(Reserva reserva) {
                OfertaEntity oferta = ofertaJpaRepository
                                .findById(reserva.getOferta().getId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "No se encontró la oferta"));

                UsuarioEntity usuario = usuarioJpaRepository
                                .findById(reserva.getUsuario().getId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "No se encontró el usuario"));

                ReservaEntity entidad = new ReservaEntity(
                                reserva.getId(),
                                oferta,
                                usuario,
                                reserva.getCantidad(),
                                reserva.getCreadaEn(),
                                reserva.getExpiraEn(),
                                reserva.getEstado());

                ReservaEntity guardada = reservaRepository.save(entidad);

                return new Reserva(
                                guardada.getId(),
                                reserva.getOferta(),
                                reserva.getUsuario(),
                                guardada.getCantidad(),
                                guardada.getCreadaEn(),
                                guardada.getExpiraEn(),
                                guardada.getEstado());
        }

        private Reserva convertirADominio(ReservaEntity entidad) {
                Oferta oferta = ofertaRepositoryPort.buscarPorId(
                                entidad.getOferta().getId());

                Usuario usuario = usuarioRepositoryPort.buscarPorId(
                                entidad.getUsuario().getId());

                return new Reserva(
                                entidad.getId(),
                                oferta,
                                usuario,
                                entidad.getCantidad(),
                                entidad.getCreadaEn(),
                                entidad.getExpiraEn(),
                                entidad.getEstado());

        }

        @Override
        @Transactional(readOnly = true)
        public List<Reserva> buscarPorUsuarioId(Long usuarioId) {
                return reservaRepository
                                .findByUsuario_IdOrderByCreadaEnDesc(usuarioId)
                                .stream()
                                .map(this::convertirADominio)
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional(readOnly = true)
        public List<Reserva> buscarPorRestauranteId(Long restauranteId) {
                return reservaRepository
                                .findByOferta_Restaurante_IdOrderByCreadaEnDesc(restauranteId)
                                .stream()
                                .map(this::convertirADominio)
                                .collect(Collectors.toList());
        }

    @Override
    @Transactional
    public List<Long> buscarIdsConfirmadasVencidas(LocalDateTime hasta) {
        return reservaRepository
                .findConfirmadasVencidasForUpdate(Reserva.Estado.CONFIRMADA, hasta)
                .stream()
                .map(ReservaEntity::getId)
                .collect(Collectors.toList());
    }
}
