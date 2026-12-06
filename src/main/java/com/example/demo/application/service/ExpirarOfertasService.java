package com.example.demo.application.service;

import com.example.demo.application.ports.in.ExpirarOfertasUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.domain.Oferta;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpirarOfertasService implements ExpirarOfertasUseCase {

    private final OfertaRepositoryPort ofertaRepository;

    public ExpirarOfertasService(OfertaRepositoryPort ofertaRepository) {
        this.ofertaRepository = ofertaRepository;
    }

    @Override
    @Transactional
    public void expirarPublicadas(LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException("La fecha actual es obligatoria");
        }

        for (Oferta oferta : ofertaRepository.buscarPublicadasVencidas(ahora)) {
            oferta.marcarVencidaSiCorresponde(ahora);
            ofertaRepository.guardar(oferta);
        }
    }
}
