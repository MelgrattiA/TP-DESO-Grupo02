package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.security.CandidatoPrincipal;
import com.CapitalHumano.trabajointegrador.service.GestorCuestionario;

@WebMvcTest(CuestionarioController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class CuestionarioControllerTest {

    private static final String CUESTIONARIO_DE_SESION = "SESSION-QUESTIONNAIRE";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorCuestionario gestorCuestionario;

    @Test
    void todasLasRutasSinSesionResponden401ProblemDetail() throws Exception {
        verificar401(get("/api/cuestionarios/actual/instrucciones"));
        verificar401(post("/api/cuestionarios/actual/iniciar").with(csrf()));
        verificar401(get("/api/cuestionarios/actual/bloque-pendiente"));
        verificar401(post("/api/cuestionarios/actual/bloques/42/respuestas")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"respuestas":[]}
                        """));
    }

    @Test
    void consultorRecibe403EnRutasDeCuestionario() throws Exception {
        Authentication consultor = UsernamePasswordAuthenticationToken.authenticated(
                "JPEREZ",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CONSULTOR")));

        verificar403(get("/api/cuestionarios/actual/instrucciones")
                .with(authentication(consultor)));
        verificar403(post("/api/cuestionarios/actual/iniciar")
                .with(csrf())
                .with(authentication(consultor)));
        verificar403(get("/api/cuestionarios/actual/bloque-pendiente")
                .with(authentication(consultor)));
        verificar403(post("/api/cuestionarios/actual/bloques/42/respuestas")
                .with(csrf())
                .with(authentication(consultor))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"respuestas":[]}
                        """));
        verifyNoInteractions(gestorCuestionario);
    }

    @Test
    void rolCandidatoSinPrincipalCandidatoRecibe401DelController()
            throws Exception {
        Authentication candidatoSinPrincipal = UsernamePasswordAuthenticationToken.authenticated(
                "usuario-no-candidato",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CANDIDATO")));

        mockMvc.perform(get("/api/cuestionarios/actual/instrucciones")
                        .with(authentication(candidatoSinPrincipal)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Debe iniciar sesión como candidato"));
    }

    @Test
    void candidatoUsaElCuestionarioGuardadoEnSuSesion() throws Exception {
        mockMvc.perform(get("/api/cuestionarios/actual/instrucciones")
                        .with(authentication(autenticacionCandidato())))
                .andExpect(status().isOk());

        verify(gestorCuestionario)
                .obtenerEstadoInstrucciones(CUESTIONARIO_DE_SESION);
    }

    @Test
    void todasLasOperacionesUsanElCuestionarioDeLaSesion() throws Exception {
        Authentication autenticacion = autenticacionCandidato();

        mockMvc.perform(post("/api/cuestionarios/actual/iniciar")
                        .with(csrf())
                        .with(authentication(autenticacion)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/cuestionarios/actual/bloque-pendiente")
                        .with(authentication(autenticacion)))
                .andExpect(status().isOk());
        mockMvc.perform(post(
                        "/api/cuestionarios/actual/bloques/42/respuestas")
                        .with(csrf())
                        .with(authentication(autenticacion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"respuestas":[]}
                                """))
                .andExpect(status().isOk());

        verify(gestorCuestionario).iniciarCuestionario(CUESTIONARIO_DE_SESION);
        verify(gestorCuestionario)
                .obtenerBloquePendiente(CUESTIONARIO_DE_SESION);
        verify(gestorCuestionario).responderBloque(
                eq(CUESTIONARIO_DE_SESION),
                eq(42L),
                anyList());
    }

    @Test
    void rutaAntiguaConClaveYaNoEstaRegistrada() throws Exception {
        mockMvc.perform(get("/api/cuestionarios/OTRO/instrucciones")
                        .with(authentication(autenticacionCandidato())))
                .andExpect(status().isNotFound());
    }

    private Authentication autenticacionCandidato() {
        CandidatoPrincipal principal =
                new CandidatoPrincipal(99002601, CUESTIONARIO_DE_SESION);
        return UsernamePasswordAuthenticationToken.authenticated(
                principal,
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CANDIDATO")));
    }

    private void verificar401(MockHttpServletRequestBuilder solicitud)
            throws Exception {
        mockMvc.perform(solicitud)
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Debe iniciar sesión"));
    }

    private void verificar403(MockHttpServletRequestBuilder solicitud)
            throws Exception {
        mockMvc.perform(solicitud)
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "No tenés permiso para realizar esta acción"));
    }
}
