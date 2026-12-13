package com.CapitalHumano.trabajointegrador.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;

/**
 * Define el acceso por perfil y errores HTTP uniformes para la API.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configura CORS y limita cada grupo de endpoints al rol que lo utiliza.
     *
     * @param http configuración de filtros web de Spring Security
     * @param objectMapper serializador JSON usado por las respuestas de seguridad
     * @return cadena de filtros de seguridad de la aplicación
     * @throws Exception si Spring Security no puede construir la cadena
     */
    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            ObjectMapper objectMapper) throws Exception {
        http
            // Conserva las reglas @CrossOrigin de los controladores.
            .cors(Customizer.withDefaults())
            .csrf(Customizer.withDefaults())
            .authorizeHttpRequests(autorizacion -> autorizacion
                // Los dos formularios de login deben ser accesibles antes de tener sesión.
                .requestMatchers("/api/auth/login/**", "/api/auth/csrf").permitAll()
                // Consultar identidad o cerrar una sesión requiere estar autenticado.
                .requestMatchers("/api/auth/me", "/api/auth/logout").authenticated()
                // Las funciones de administración y evaluación son del consultor.
                .requestMatchers(
                        "/api/puestos/**",
                        "/api/candidatos/**",
                        "/api/competencias/**",
                        "/api/factores/**",
                        "/api/preguntas/**",
                        "/api/OpcionRespuesta/**",
                        "/api/evaluar/**",
                        "/api/orden-merito/**")
                    .hasRole("CONSULTOR")
                // El cuestionario solo puede ser usado por el candidato de la sesión.
                .requestMatchers("/api/cuestionarios/**").hasRole("CANDIDATO")
                // Spring puede despachar errores por esta ruta sin iniciar un redirect de login.
                .requestMatchers("/error").permitAll()
                // Cierra por defecto cualquier ruta que no se haya asignado explícitamente.
                .anyRequest().denyAll())
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint((request, response, exception) ->
                    escribirProblema(
                            response,
                            objectMapper,
                            HttpStatus.UNAUTHORIZED,
                            "Debe iniciar sesión"))
                .accessDeniedHandler((request, response, exception) ->
                    escribirProblema(
                            response,
                            objectMapper,
                            HttpStatus.FORBIDDEN,
                            "No tenés permiso para realizar esta acción")));

        return http.build();
    }

    private void escribirProblema(
            HttpServletResponse response,
            ObjectMapper objectMapper,
            HttpStatus estado,
            String detalle) throws IOException {
        ProblemDetail problema =
                ProblemDetail.forStatusAndDetail(estado, detalle);
        response.setStatus(estado.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), problema);
    }
}
