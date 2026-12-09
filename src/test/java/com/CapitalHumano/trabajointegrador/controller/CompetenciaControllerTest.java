package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaDetallesDTO;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.service.GestorCompetencia;

@WebMvcTest(CompetenciaController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class CompetenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorCompetencia gestorCompetencia;

    @Test
    void buscaCompetenciasConFiltrosYDevuelveDtos() throws Exception {
        when(gestorCompetencia.buscarCompetencias(10, "ana"))
                .thenReturn(List.of(new CompetenciaDetallesDTO(
                        10,
                        "Análisis",
                        "Resolución de problemas")));

        mockMvc.perform(comoConsultor(get("/api/competencias")
                        .param("codigo", "10")
                        .param("nombre", "ana")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value(10))
                .andExpect(jsonPath("$[0].nombre").value("Análisis"))
                .andExpect(jsonPath("$[0].descripcion")
                        .value("Resolución de problemas"));

        verify(gestorCompetencia).buscarCompetencias(10, "ana");
    }

    @Test
    void buscaCompetenciasSinFiltrosYDevuelveLista() throws Exception {
        when(gestorCompetencia.buscarCompetencias(null, null))
                .thenReturn(List.of(new CompetenciaDetallesDTO(
                        1,
                        "Liderazgo",
                        null)));

        mockMvc.perform(comoConsultor(get("/api/competencias")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Liderazgo"));

        verify(gestorCompetencia).buscarCompetencias(null, null);
    }

    @Test
    void devuelveBadRequestCuandoCodigoDeBusquedaEsNoPositivo()
            throws Exception {
        String mensaje = "El código de competencia debe ser mayor a cero.";
        when(gestorCompetencia.buscarCompetencias(0, null))
                .thenThrow(new IllegalArgumentException(mensaje));

        mockMvc.perform(comoConsultor(get("/api/competencias")
                        .param("codigo", "0")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void creaCompetenciaYDevuelve201() throws Exception {
        when(gestorCompetencia.crearCompetencia(any()))
                .thenReturn(new CompetenciaDetallesDTO(
                        20,
                        "Comunicación",
                        "Expresión clara"));

        mockMvc.perform(comoConsultor(post("/api/competencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": 20,
                                  "nombre": "Comunicación",
                                  "descripcion": "Expresión clara"
                                }
                                """)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value(20))
                .andExpect(jsonPath("$.nombre").value("Comunicación"))
                .andExpect(jsonPath("$.descripcion").value("Expresión clara"));
    }

    @Test
    void crearCompetenciaInvalidaDevuelve400ConErroresPorCampo()
            throws Exception {
        mockMvc.perform(comoConsultor(post("/api/competencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": 0,
                                  "nombre": "   ",
                                  "descripcion": ""
                                }
                                """)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.codigo").isArray())
                .andExpect(jsonPath("$.errores.nombre").isArray());

        verifyNoInteractions(gestorCompetencia);
    }

    @Test
    void crearCompetenciaDuplicadaDevuelve409ProblemDetail() throws Exception {
        String mensaje = "Ya existe una competencia con el código 10.";
        when(gestorCompetencia.crearCompetencia(any()))
                .thenThrow(new IllegalStateException(mensaje));

        mockMvc.perform(comoConsultor(post("/api/competencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": 10,
                                  "nombre": "Liderazgo",
                                  "descripcion": null
                                }
                                """)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void sinSesionDevuelve401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/competencias"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Debe iniciar sesión"));

        mockMvc.perform(post("/api/competencias")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": 20,
                                  "nombre": "Comunicación"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Debe iniciar sesión"));
    }

    @Test
    void candidatoNoPuedeConsultarNiCrearCompetencias() throws Exception {
        mockMvc.perform(get("/api/competencias")
                        .with(user("99002601").roles("CANDIDATO")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("No tenés permiso para realizar esta acción"));

        mockMvc.perform(post("/api/competencias")
                        .with(user("99002601").roles("CANDIDATO"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": 20,
                                  "nombre": "Comunicación"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("No tenés permiso para realizar esta acción"));
    }

    private MockHttpServletRequestBuilder comoConsultor(
            MockHttpServletRequestBuilder solicitud) {
        return solicitud.with(user("JPEREZ").roles("CONSULTOR"))
                .with(csrf());
    }
}

