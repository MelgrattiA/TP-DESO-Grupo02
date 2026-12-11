package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaBusquedaDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaResponseDTO;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.service.GestorOpcionRespuesta;

@WebMvcTest(OpcionRespuestaController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class OpcionRespuestaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorOpcionRespuesta gestorOpcionRespuesta;

    @Test
    void requiereSesionParaGestionarOpciones() throws Exception {
        mockMvc.perform(get("/api/OpcionRespuesta"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void restringeLaGestionAlRolConsultor() throws Exception {
        Authentication candidato = UsernamePasswordAuthenticationToken.authenticated(
                "candidato",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CANDIDATO")));

        mockMvc.perform(get("/api/OpcionRespuesta")
                        .with(authentication(candidato)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(gestorOpcionRespuesta);
    }

    @Test
    void consultorBuscaPorNombreYRecibeNombreYDescripcion() throws Exception {
        when(gestorOpcionRespuesta.buscarOpcionRespuesta("Likert"))
                .thenReturn(List.of(new OpcionRespuestaBusquedaDTO(
                        "Escala Likert",
                        "Cinco niveles")));

        mockMvc.perform(get("/api/OpcionRespuesta")
                        .param("nombreOpcionRespuesta", "Likert")
                        .with(authentication(autenticacionConsultor())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Escala Likert"))
                .andExpect(jsonPath("$[0].descripcion").value("Cinco niveles"));

        verify(gestorOpcionRespuesta).buscarOpcionRespuesta("Likert");
    }

    @Test
    void consultorDaDeAltaUnaOpcionYRecibe201() throws Exception {
        when(gestorOpcionRespuesta.crearOpcionRespuesta(
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new OpcionRespuestaResponseDTO(
                        15L,
                        "SÍ/NO",
                        "Respuesta binaria"));

        mockMvc.perform(post("/api/OpcionRespuesta")
                        .with(csrf())
                        .with(authentication(autenticacionConsultor()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Sí/No",
                                  "descripcion": "Respuesta binaria",
                                  "opciones": [
                                    {"ordenVisualizacion": 1, "descripcion": "Sí"},
                                    {"ordenVisualizacion": 2, "descripcion": "No"}
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idOpcionRespuesta").value(15))
                .andExpect(jsonPath("$.nombre").value("SÍ/NO"));
    }

    @Test
    void altaRechazaDescripcionesDeItemMayoresAlLimite() throws Exception {
        String descripcion = "x".repeat(256);
        String solicitud = """
                {
                  "nombre": "Escala",
                  "descripcion": "Niveles",
                  "opciones": [
                    {"ordenVisualizacion": 1, "descripcion": "%s"}
                  ]
                }
                """.formatted(descripcion);

        mockMvc.perform(post("/api/OpcionRespuesta")
                        .with(csrf())
                        .with(authentication(autenticacionConsultor()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(solicitud))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['opciones[0].descripcion']")
                        .isArray());

        verifyNoInteractions(gestorOpcionRespuesta);
    }

    private Authentication autenticacionConsultor() {
        return UsernamePasswordAuthenticationToken.authenticated(
                "consultor",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CONSULTOR")));
    }
}
