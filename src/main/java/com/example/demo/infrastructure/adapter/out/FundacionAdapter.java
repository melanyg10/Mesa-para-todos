package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.ports.out.FundacionRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Fundacion;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class FundacionAdapter implements FundacionRepositoryPort {

    private final FundacionRepository fundacionRepository;
    private final UsuarioRepository usuarioJpaRepository;
    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public FundacionAdapter(
            FundacionRepository fundacionRepository,
            UsuarioRepository usuarioJpaRepository,
            UsuarioRepositoryPort usuarioRepositoryPort) {
        this.fundacionRepository = fundacionRepository;
        this.usuarioJpaRepository = usuarioJpaRepository;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Fundacion buscarPorUsuarioId(Long usuarioId) {
        FundacionEntity entidad = fundacionRepository.findByUsuario_Id(usuarioId);
        if (entidad == null) {
            return null;
        }

        return new Fundacion(
                entidad.getId(),
                usuarioRepositoryPort.buscarPorId(entidad.getUsuario().getId()),
                entidad.getNombre(),
                entidad.getDireccion(),
                entidad.getTelefono());
    }

    @Override
    @Transactional
    public Fundacion guardar(Fundacion fundacion) {
        UsuarioEntity usuarioEntidad = usuarioJpaRepository
                .findById(fundacion.getUsuario().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el usuario"));

        FundacionEntity entidad = new FundacionEntity(
                fundacion.getId(),
                usuarioEntidad,
                fundacion.getNombre(),
                fundacion.getDireccion(),
                fundacion.getTelefono());

        FundacionEntity guardada = fundacionRepository.save(entidad);

        return new Fundacion(
                guardada.getId(),
                fundacion.getUsuario(),
                guardada.getNombre(),
                guardada.getDireccion(),
                guardada.getTelefono());
    }
}
