package com.example.demo.application.service;

import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.application.ports.in.GestionarDireccionRestauranteUseCase;
import com.example.demo.application.ports.in.GestionarPerfilUseCase;
import com.example.demo.application.ports.out.FundacionRepositoryPort;
import com.example.demo.application.ports.out.RestauranteRepositoryPort;
import com.example.demo.application.ports.out.UsuarioRepositoryPort;
import com.example.demo.domain.Fundacion;
import com.example.demo.domain.Perfil;
import com.example.demo.domain.Restaurante;
import com.example.demo.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GestionarPerfilService implements GestionarPerfilUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final RestauranteRepositoryPort restauranteRepository;
    private final FundacionRepositoryPort fundacionRepository;
    private final GestionarDireccionRestauranteUseCase direccionRestaurante;

    public GestionarPerfilService(
            UsuarioRepositoryPort usuarioRepository,
            RestauranteRepositoryPort restauranteRepository,
            FundacionRepositoryPort fundacionRepository,
            GestionarDireccionRestauranteUseCase direccionRestaurante) {
        this.usuarioRepository = usuarioRepository;
        this.restauranteRepository = restauranteRepository;
        this.fundacionRepository = fundacionRepository;
        this.direccionRestaurante = direccionRestaurante;
    }

    @Override
    @Transactional(readOnly = true)
    public Perfil consultar(String correoUsuario) {
        Usuario usuario = obtenerUsuarioActivo(correoUsuario);
        return construirPerfil(usuario);
    }

    @Override
    @Transactional
    public Perfil actualizar(
            String correoUsuario,
            String nombre,
            String telefono,
            String nombreOrganizacion,
            String direccion,
            boolean aceptaUsoDireccion) {
        Usuario actual = obtenerUsuarioActivo(correoUsuario);
        String nombreLimpio = textoObligatorio(nombre, "El nombre es obligatorio");
        String telefonoLimpio = textoOpcional(telefono);

        Usuario actualizado = new Usuario(
                actual.getId(),
                nombreLimpio,
                actual.getCorreo(),
                actual.getPasswordHash(),
                actual.getRol(),
                actual.isActivo(),
                actual.getTelefono());
        actualizado = usuarioRepository.guardar(actualizado);

        if (actualizado.getRol() == Usuario.Rol.COMPRADOR) {
            actualizado = new Usuario(
                    actualizado.getId(),
                    actualizado.getNombre(),
                    actualizado.getCorreo(),
                    actualizado.getPasswordHash(),
                    actualizado.getRol(),
                    actualizado.isActivo(),
                    telefonoLimpio);
            actualizado = usuarioRepository.guardar(actualizado);
        } else if (actualizado.getRol() == Usuario.Rol.RESTAURANTE) {
            actualizarRestaurante(
                    actualizado,
                    nombreOrganizacion,
                    direccion,
                    telefonoLimpio,
                    aceptaUsoDireccion);
        } else if (actualizado.getRol() == Usuario.Rol.FUNDACION) {
            actualizarFundacion(actualizado, nombreOrganizacion, direccion, telefonoLimpio);
        }

        return construirPerfil(actualizado);
    }

    private void actualizarRestaurante(
            Usuario usuario,
            String nombreOrganizacion,
            String direccion,
            String telefono,
            boolean aceptaUsoDireccion) {
        Restaurante actual = restauranteRepository.buscarPorUsuarioId(usuario.getId());
        if (actual == null) {
            throw new IllegalStateException("La cuenta no tiene un restaurante asociado");
        }

        String nombreNegocio = textoObligatorio(
                nombreOrganizacion,
                "El nombre del restaurante es obligatorio");
        String direccionLimpia = textoObligatorio(
                direccion,
                "La dirección del restaurante es obligatoria");
        Restaurante ubicacion = actual;

        if (!actual.getDireccion().equals(direccionLimpia)) {
            ubicacion = direccionRestaurante.actualizarDireccion(
                    usuario.getCorreo(),
                    direccionLimpia,
                    aceptaUsoDireccion);
        }

        restauranteRepository.guardar(new Restaurante(
                actual.getId(),
                usuario,
                nombreNegocio,
                ubicacion.getDireccion(),
                telefono,
                ubicacion.getLatitud(),
                ubicacion.getLongitud()));
    }

    private void actualizarFundacion(
            Usuario usuario,
            String nombreOrganizacion,
            String direccion,
            String telefono) {
        Fundacion actual = fundacionRepository.buscarPorUsuarioId(usuario.getId());
        if (actual == null) {
            throw new IllegalStateException("La cuenta no tiene una fundación asociada");
        }

        fundacionRepository.guardar(new Fundacion(
                actual.getId(),
                usuario,
                textoObligatorio(nombreOrganizacion, "El nombre de la fundación es obligatorio"),
                textoObligatorio(direccion, "La dirección de la fundación es obligatoria"),
                telefono));
    }

    private Perfil construirPerfil(Usuario usuario) {
        return switch (usuario.getRol()) {
            case COMPRADOR -> new Perfil(
                    usuario.getNombre(), usuario.getCorreo(), usuario.getRol(),
                    usuario.getTelefono(), null, null);
            case RESTAURANTE -> {
                Restaurante restaurante = restauranteRepository.buscarPorUsuarioId(usuario.getId());
                if (restaurante == null) {
                    throw new IllegalStateException("La cuenta no tiene un restaurante asociado");
                }
                yield new Perfil(
                        usuario.getNombre(), usuario.getCorreo(), usuario.getRol(),
                        restaurante.getTelefono(), restaurante.getNombre(), restaurante.getDireccion());
            }
            case FUNDACION -> {
                Fundacion fundacion = fundacionRepository.buscarPorUsuarioId(usuario.getId());
                if (fundacion == null) {
                    throw new IllegalStateException("La cuenta no tiene una fundación asociada");
                }
                yield new Perfil(
                        usuario.getNombre(), usuario.getCorreo(), usuario.getRol(),
                        fundacion.getTelefono(), fundacion.getNombre(), fundacion.getDireccion());
            }
        };
    }

    private Usuario obtenerUsuarioActivo(String correoUsuario) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correoUsuario);
        if (usuario == null || !usuario.isActivo()) {
            throw new AccesoDenegadoException("La cuenta no está disponible");
        }
        return usuario;
    }

    private String textoObligatorio(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    private String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
