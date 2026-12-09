package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
import com.CapitalHumano.trabajointegrador.dto.CaracteristicaPuestoDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaDTO;
import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.service.GestorPuesto;

@WebMvcTest(PuestoController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class PuestoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorPuesto gestorPuesto;

    @Test
    void buscaPuestosConFiltrosYDevuelveDtos() throws Exception {
        when(gestorPuesto.buscarPuestos("A", "puesto", "empresa"))
                .thenReturn(List.of(
                        new PuestoDTO("puesto1", "empresa", "AA1")));

        mockMvc.perform(comoConsultor(get("/api/puestos")
                        .param("codigo", "A")
                        .param("nombre", "puesto")
                        .param("empresa", "empresa")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("AA1"))
                .andExpect(jsonPath("$[0].nombre").value("puesto1"))
                .andExpect(jsonPath("$[0].empresa").value("empresa"));

        verify(gestorPuesto).buscarPuestos("A", "puesto", "empresa");
    }

    @Test
    void devuelveBadRequestCuandoLaBusquedaNoTieneCriterios()
            throws Exception {
        String mensaje = "Debe ingresar al menos un criterio de búsqueda";
        when(gestorPuesto.buscarPuestos(null, null, null))
                .thenThrow(new IllegalArgumentException(mensaje));

        mockMvc.perform(comoConsultor(get("/api/puestos")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(mensaje));

        verify(gestorPuesto).buscarPuestos(null, null, null);
    }

    @Test
    void sinSesionDevuelve401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/puestos").param("codigo", "P-100"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Debe iniciar sesión"));
    }

    @Test
    void candidatoNoPuedeConsultarPuestos() throws Exception {
        mockMvc.perform(get("/api/puestos")
                        .with(user("99002601").roles("CANDIDATO"))
                        .param("codigo", "P-100"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("No tenés permiso para realizar esta acción"));
    }

    @Test
    void rutasNoListadasSeDeniegan() throws Exception {
        mockMvc.perform(comoConsultor(get("/api/ruta-no-listada")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("No tenés permiso para realizar esta acción"));
    }

    @Test
    void rutaErrorNoSeBloqueaPorLaAutorizacion() throws Exception {
        mockMvc.perform(comoConsultor(get("/error")))
                .andExpect(result -> Assertions.assertThat(
                                result.getResponse().getStatus())
                        .isNotIn(401, 403));
    }

    @Test
    void obtieneCompetenciasYDevuelveDtos() throws Exception {
        when(gestorPuesto.obtenerCompetencias())
                .thenReturn(List.of(
                        new CompetenciaDTO(123, "Competencia1"),
                        new CompetenciaDTO(456, "Competencia2")));

        mockMvc.perform(comoConsultor(get("/api/puestos/competencias")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value(123))
                .andExpect(jsonPath("$[0].nombre").value("Competencia1"))
                .andExpect(jsonPath("$[1].codigo").value(456))
                .andExpect(jsonPath("$[1].nombre").value("Competencia2"));

        verify(gestorPuesto).obtenerCompetencias();
    }

    @Test
    void creaPuestoYDevuelveCreated() throws Exception {
        String cuerpo = """
                {
                    "codigo": "P-100",
                    "nombre": "Analista",
                    "descripcion": "Analiza datos",
                    "empresa": "Acme",
                    "caracteristicas": [
                        {"codigo": 123, "ponderacion": 7.5}
                    ]
                }
                """;

        mockMvc.perform(comoConsultor(post("/api/puestos/nuevo")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo)))
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "El puesto Analista se ha creado correctamente"));

        verify(gestorPuesto).crearPuesto(
                eq("P-100"),
                eq("Analista"),
                eq("Analiza datos"),
                eq("Acme"),
                org.mockito.ArgumentMatchers
                        .<List<CaracteristicaPuestoDTO>>argThat(caracteristicas ->
                                caracteristicas.size() == 1
                                        && caracteristicas.get(0).getCodigo().equals(123)
                                        && caracteristicas.get(0).getPonderacion()
                                                .compareTo(new BigDecimal("7.5")) == 0));
    }

    @Test
    void devuelveBadRequestCuandoElAltaEsInvalida() throws Exception {
        String mensaje = "Faltan ingresar datos en los campos: Código";
        doThrow(new IllegalArgumentException(mensaje)).when(gestorPuesto).crearPuesto(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any());

        mockMvc.perform(comoConsultor(post("/api/puestos/nuevo")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "codigo": null,
                                    "nombre": "Analista",
                                    "descripcion": "Analiza datos",
                                    "empresa": "Acme",
                                    "caracteristicas": [
                                        {"codigo": 123, "ponderacion": 7.5}
                                    ]
                                }
                                """)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(mensaje));
    }

    @Test
    void devuelveBadRequestCuandoElCuerpoDelAltaEstaAusente() throws Exception {
        String mensaje = "Faltan ingresar datos en los campos: Código, Nombre del Puesto, "
                + "Descripción, Empresa, Características del Puesto";
        doThrow(new IllegalArgumentException(mensaje)).when(gestorPuesto)
                .crearPuesto(null, null, null, null, null);

        mockMvc.perform(comoConsultor(post("/api/puestos/nuevo")
                        .with(csrf())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(mensaje));

        verify(gestorPuesto).crearPuesto(null, null, null, null, null);
    }

    private MockHttpServletRequestBuilder comoConsultor(
            MockHttpServletRequestBuilder solicitud) {
        return solicitud.with(user("JPEREZ").roles("CONSULTOR"));
    }
}
