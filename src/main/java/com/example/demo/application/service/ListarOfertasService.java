package com.example.demo.application.service;

import com.example.demo.application.ports.in.ListarOfertasUseCase;
import com.example.demo.application.ports.out.OfertaRepositoryPort;
import com.example.demo.domain.Oferta;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListarOfertasService implements ListarOfertasUseCase {

    private final OfertaRepositoryPort ofertaRepository;

    public ListarOfertasService(OfertaRepositoryPort ofertaRepository) {
        this.ofertaRepository = ofertaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Oferta> listar(LocalDateTime ahora) {
        if (ahora == null) {
            throw new IllegalArgumentException(
                    "La fecha actual es obligatoria");
        }

        return ofertaRepository.buscarDisponibles(ahora);
    }
}