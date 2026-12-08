package com.CapitalHumano.trabajointegrador.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ldap.AuthenticationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    // Inyecta el AuthenticationManager configurado para la autenticación LDAP de consultores.
    private final AuthenticationManager consultorAuthenticationManager;
    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();
    // Clase interna para representar la solicitud de login de un consultor.
    public record LoginConsultorRequest(String usuario, String password) {}

    // Endpoint para el login de usuarios consultores mediante LDAP.
    @PostMapping("/login/consultor")
    public ResponseEntity<?> loginConsultor(@RequestBody LoginConsultorRequest body,
                                            HttpServletRequest request,
                                            HttpServletResponse response) {
        String mensajeError = "El usuario o la contraseña no son válidos";
    
        // Valida que el usuario y la contraseña no sean nulos o vacíos.
        if (body.usuario() == null || body.usuario().isBlank()
                || body.password() == null || body.password().isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje", mensajeError));
        }
        
        // Intenta autenticar al usuario consultor mediante LDAP.
        try {
            Authentication auth = consultorAuthenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                    body.usuario().toUpperCase(), body.password()));

            if (request.getSession(false) != null) request.changeSessionId();
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            securityContextRepository.saveContext(context, request, response);

            return ResponseEntity.ok(Map.of("rol", "CONSULTOR", "usuario", auth.getName()));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje", mensajeError));
        }
    }
}