package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.IniciarSesionUseCase;
import com.example.demo.domain.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final IniciarSesionUseCase iniciarSesionUseCase;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    public AuthController(
            IniciarSesionUseCase iniciarSesionUseCase,
            SecurityContextRepository securityContextRepository,
            SessionAuthenticationStrategy sessionAuthenticationStrategy) {
        this.iniciarSesionUseCase = iniciarSesionUseCase;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
    }

    @GetMapping("/csrf")
    public CsrfToken obtenerTokenCsrf(CsrfToken token) {
        return token;
    }

    @PostMapping("/login")
    public SesionResponse iniciarSesion(
            @Valid @RequestBody IniciarSesionRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        Usuario usuario = iniciarSesionUseCase.iniciarSesion(
                request.getCorreo(),
                request.getContrasena());

        Authentication autenticacion = UsernamePasswordAuthenticationToken.authenticated(
                usuario.getCorreo(),
                null,
                List.of(new SimpleGrantedAuthority(
                        "ROLE_" + usuario.getRol().name())));

        sessionAuthenticationStrategy.onAuthentication(
                autenticacion,
                servletRequest,
                servletResponse);

        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        securityContextRepository.saveContext(
                contexto,
                servletRequest,
                servletResponse);

        return new SesionResponse(usuario);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion(
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        logoutHandler.logout(
                servletRequest,
                servletResponse,
                SecurityContextHolder.getContext().getAuthentication());
        return ResponseEntity.noContent().build();
    }

}
