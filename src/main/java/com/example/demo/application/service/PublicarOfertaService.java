package com.example.demo.application.service;

import com.example.demo.application.ports.in.PublicarOfertaUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Usuario;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PublicarOfertaService implements PublicarOfertaUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public PublicarOfertaService(
            OfertaRepositoryPort ofertaRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.ofertaRepository = ofertaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Oferta publicar(
            Long ofertaId,
            String correoUsuario,
            LocalDateTime ahora) {
        if (ofertaId == null) {
            throw new IllegalArgumentException(
                    "El ID de la oferta es obligatorio");
        }

        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        Oferta oferta = ofertaRepository.buscarPorIdParaReservar(ofertaId);

        if (oferta == null) {
            throw new IllegalArgumentException(
                    "No se encontró la oferta");
        }

        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE
                || !oferta.getRestaurante().getUsuario().getId()
                        .equals(usuario.getId())) {
            throw new AccesoDenegadoException(
                    "Solo el restaurante dueño puede publicar esta oferta");
        }

        oferta.publicar(ahora);

        return ofertaRepository.guardar(oferta);
    }
}
