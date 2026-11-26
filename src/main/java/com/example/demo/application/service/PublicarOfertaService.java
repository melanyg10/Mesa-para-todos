package com.example.demo.application.service;

import com.example.demo.application.ports.in.PublicarOfertaUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.domain.Oferta;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PublicarOfertaService implements PublicarOfertaUseCase {

    private final OfertaRepositoryPort ofertaRepository;

    public PublicarOfertaService(OfertaRepositoryPort ofertaRepository) {
        this.ofertaRepository = ofertaRepository;
    }

    @Override
    @Transactional
    public Oferta publicar(Long ofertaId, LocalDateTime ahora) {
        if (ofertaId == null) {
            throw new IllegalArgumentException(
                    "El ID de la oferta es obligatorio");
        }

        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        Oferta oferta = ofertaRepository.buscarPorId(ofertaId);

        if (oferta == null) {
            throw new IllegalArgumentException(
                    "No se encontró la oferta");
        }

        oferta.publicar(ahora);

        return ofertaRepository.guardar(oferta);
    }
}