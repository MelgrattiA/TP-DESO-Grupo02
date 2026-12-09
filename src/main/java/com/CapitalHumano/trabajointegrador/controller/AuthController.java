package com.CapitalHumano.trabajointegrador.controller;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.security.CandidatoPrincipal;
import com.CapitalHumano.trabajointegrador.service.CandidatoAuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);
    private static final String CONSULTOR_ERROR =
            "El usuario o la contraseña no son válidos";
    private static final String CANDIDATO_ERROR =
            "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato";
    private static final String LDAP_ERROR =
            "El servicio de autenticación no está disponible. Intente más tarde";

    // Inyecta el AuthenticationManager configurado para la autenticación LDAP de consultores.
    private final AuthenticationManager consultorAuthenticationManager;
    private final CandidatoAuthService candidatoAuthService;
    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();
    // Clase interna para representar la solicitud de login de un consultor.
    public record LoginConsultorRequest(String usuario, String password) {}
    public record LoginCandidatoRequest(
            String tipoDocumento,
            Integer nroDocumento,
            String clave) {}

    @GetMapping("/csrf")
    public Map<String, String> csrfToken(
            @RequestAttribute("_csrf") CsrfToken csrfToken) {
        return Map.of("token", csrfToken.getToken());
    }

    // Endpoint para el login de usuarios consultores mediante LDAP.
    @PostMapping("/login/consultor")
    public ResponseEntity<?> loginConsultor(@RequestBody LoginConsultorRequest body,
                                            HttpServletRequest request,
                                            HttpServletResponse response) {
        // Valida que el usuario y la contraseña no sean nulos o vacíos.
        if (body.usuario() == null || body.usuario().isBlank()
                || body.password() == null || body.password().isBlank()) {
            return respuestaProblema(HttpStatus.UNAUTHORIZED, CONSULTOR_ERROR);
        }
        
        // Intenta autenticar al usuario consultor mediante LDAP.
        try {
            Authentication auth = consultorAuthenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                    body.usuario().toUpperCase(), body.password()));
            guardarSesion(request, response, auth);

            return ResponseEntity.ok(Map.of("rol", "CONSULTOR", "usuario", auth.getName()));

        } catch (BadCredentialsException e) {
            return respuestaProblema(HttpStatus.UNAUTHORIZED, CONSULTOR_ERROR);
        } catch (InternalAuthenticationServiceException e) {
            LOGGER.warn("LDAP no disponible: {}", e.getClass().getName());
            return respuestaProblema(HttpStatus.SERVICE_UNAVAILABLE, LDAP_ERROR);
        } catch (org.springframework.security.authentication.AuthenticationServiceException e) {
            LOGGER.warn("LDAP no disponible: {}", e.getClass().getName());
            return respuestaProblema(HttpStatus.SERVICE_UNAVAILABLE, LDAP_ERROR);
        } catch (AuthenticationException e) {
            return respuestaProblema(HttpStatus.UNAUTHORIZED, CONSULTOR_ERROR);
        }
    }

    /**
     * Valida documento y clave de un candidato y crea una sesión con rol candidato.
     *
     * @param body datos ingresados en la pantalla de acceso candidato
     * @param request solicitud HTTP para guardar y rotar la sesión
     * @param response respuesta HTTP que recibe la cookie de sesión
     * @return principal candidato sin exponer su clave
     */
    @PostMapping("/login/candidato")
    public ResponseEntity<?> loginCandidato(
            @RequestBody LoginCandidatoRequest body,
            HttpServletRequest request,
            HttpServletResponse response) {
        if (body == null) {
            return respuestaProblema(HttpStatus.UNAUTHORIZED, CANDIDATO_ERROR);
        }

        var principal = candidatoAuthService.autenticar(
                body.tipoDocumento(),
                body.nroDocumento(),
                body.clave());
        if (principal.isEmpty()) {
            return respuestaProblema(HttpStatus.UNAUTHORIZED, CANDIDATO_ERROR);
        }

        CandidatoPrincipal candidato = principal.get();
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(
                candidato,
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CANDIDATO")));

        guardarSesion(request, response, auth);
        return ResponseEntity.ok(Map.of(
                "rol", "CANDIDATO",
                "usuario", candidato.idCandidato()));
    }

    /**
     * Devuelve la identidad autorizada de la sesión actual.
     *
     * @param auth autenticación resuelta por el filtro de Spring Security
     * @return rol y usuario, o 401 si no existe una autenticación válida
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return respuestaProblema(HttpStatus.UNAUTHORIZED,
                    "Debe iniciar sesión");
        }

        boolean consultor = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CONSULTOR".equals(a.getAuthority()));
        boolean candidato = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CANDIDATO".equals(a.getAuthority()));
        if (!consultor && !candidato) {
            return respuestaProblema(HttpStatus.UNAUTHORIZED,
                    "Debe iniciar sesión");
        }

        if (candidato && auth.getPrincipal() instanceof CandidatoPrincipal principal) {
            return ResponseEntity.ok(Map.of(
                    "rol", "CANDIDATO",
                    "usuario", principal.idCandidato()));
        }

        if (consultor) {
            return ResponseEntity.ok(Map.of(
                    "rol", "CONSULTOR",
                    "usuario", auth.getName()));
        }

        return respuestaProblema(HttpStatus.UNAUTHORIZED,
                "Debe iniciar sesión");
    }

    /**
     * Cierra una sesión incluso si ya no existe en el servidor.
     *
     * @param request solicitud HTTP que contiene la sesión
     * @param response respuesta para borrar la cookie JSESSIONID
     * @return 200 sin contenido sensible
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        SecurityContextHolder.clearContext();
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        ResponseCookie cookie = ResponseCookie.from("JSESSIONID", "")
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
        response.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok().build();
    }

    private void guardarSesion(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication auth) {
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        securityContextRepository.saveContext(context, request, response);
        SecurityContextHolder.setContext(context);
    }

    private ResponseEntity<ProblemDetail> respuestaProblema(
            HttpStatus estado,
            String detalle) {
        ProblemDetail problema =
                ProblemDetail.forStatusAndDetail(estado, detalle);
        return ResponseEntity.status(estado)
                .contentType(MediaType.parseMediaType(
                        MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .body(problema);
    }
}