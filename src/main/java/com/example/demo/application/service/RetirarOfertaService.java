package com.example.demo.application.service;

import com.example.demo.application.ports.in.RetirarOfertaUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.domain.Oferta;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RetirarOfertaService implements RetirarOfertaUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public RetirarOfertaService(
            OfertaRepositoryPort ofertaRepository,
            UsuarioRepositoryPort usuarioRepository) {
        this.ofertaRepository = ofertaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Oferta retirar(Long ofertaId, String correoUsuario) {
        Oferta oferta = ofertaRepository.buscarPorIdParaReservar(ofertaId);

        if (oferta == null) {
            throw new IllegalArgumentException("No se encontró la oferta");
        }

        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Usuario.Rol.RESTAURANTE
                || !oferta.getRestaurante().getUsuario().getId()
                        .equals(usuario.getId())) {
            throw new AccesoDenegadoException(
                    "Solo el restaurante dueño puede retirar esta oferta");
        }

        oferta.retirar();
        return ofertaRepository.guardar(oferta);
    }
}
