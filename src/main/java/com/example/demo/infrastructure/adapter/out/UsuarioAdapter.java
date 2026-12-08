package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Usuario;
import java.util.Locale;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioAdapter implements UsuarioRepositoryPort {

    private final UsuarioRepository usuarioRepository;

    public UsuarioAdapter(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public Usuario buscarPorId(Long id) {
        UsuarioEntity entidad = usuarioRepository.findById(id).orElse(null);

        if (entidad == null) {
            return null;
        }

        return new Usuario(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCorreo(),
                entidad.getPasswordHash(),
                entidad.getRol(),
                entidad.isActivo(),
                entidad.getTelefono());
    }

    @Override
    public Usuario buscarPorCorreo(String correo) {
        UsuarioEntity entidad = usuarioRepository.findByCorreo(
                correo.trim().toLowerCase(Locale.ROOT));

        if (entidad == null) {
            return null;
        }

        return new Usuario(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCorreo(),
                entidad.getPasswordHash(),
                entidad.getRol(),
                entidad.isActivo(),
                entidad.getTelefono());
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        UsuarioEntity entidad = new UsuarioEntity(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getPasswordHash(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getTelefono());

        UsuarioEntity guardada = usuarioRepository.save(entidad);

        return new Usuario(
                guardada.getId(),
                guardada.getNombre(),
                guardada.getCorreo(),
                guardada.getPasswordHash(),
                guardada.getRol(),
                guardada.isActivo(),
                guardada.getTelefono());
    }
}
