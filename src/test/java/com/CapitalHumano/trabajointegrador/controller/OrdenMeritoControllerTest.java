package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import com.CapitalHumano.trabajointegrador.dto.PuestoOrdenMeritoDTO;
import com.CapitalHumano.trabajointegrador.dto.EvaluacionesResponse;
import com.CapitalHumano.trabajointegrador.dto.ReporteOrdenMeritoDTO;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.exception.PuestoNoEncontradoException;
import com.CapitalHumano.trabajointegrador.exception.PuestoSinCompetenciasException;
import com.CapitalHumano.trabajointegrador.service.GestorOrdenMerito;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
@WebMvcTest(OrdenMeritoController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class OrdenMeritoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorOrdenMerito gestorOrdenMerito;

    @Test
    void buscaPuestosYDevuelveDtos() throws Exception {
        when(gestorOrdenMerito.buscarPuestos("P-100", null, null))
                .thenReturn(List.of(
                        new PuestoOrdenMeritoDTO(
                                "P-100", "Analista", "Acme", 2L, 3L)));

        mockMvc.perform(comoConsultor(get("/api/orden-merito/puestos")
                        .param("codigo", "P-100")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("P-100"))
                .andExpect(jsonPath("$[0].candidatos").value(2));
    }

    @Test
    void devuelveBadRequestCuandoLaBusquedaNoTieneCriterios() throws Exception {
        when(gestorOrdenMerito.buscarPuestos(null, null, null))
                .thenThrow(new IllegalArgumentException(
                        "Debe ingresar al menos un criterio de búsqueda"));

        mockMvc.perform(comoConsultor(get("/api/orden-merito/puestos")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Debe ingresar al menos un criterio de búsqueda"));
    }

    @Test
    void generaReporteDelPuestoSeleccionado() throws Exception {
        when(gestorOrdenMerito.generarReporteOrdenMeritoParaTodos("P-100"))
                .thenReturn(new ReporteOrdenMeritoDTO(
                        List.of(), List.of(), Map.of("Activo", List.of())));

        mockMvc.perform(comoConsultor(get(
                        "/api/orden-merito/puestos/P-100/reporte")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobados").isEmpty())
                .andExpect(jsonPath("$.cuestionariosSinCompletarPorEstado.Activo")
                        .isArray());
        verify(gestorOrdenMerito).generarReporteOrdenMeritoParaTodos("P-100");
    }

    @Test
    void obtieneEvaluacionesDelPuesto() throws Exception {
        when(gestorOrdenMerito.obtenerEvaluaciones("P-100"))
                .thenReturn(List.of(
                        new EvaluacionesResponse(1L),
                        new EvaluacionesResponse(2L)));

        mockMvc.perform(comoConsultor(get(
                        "/api/orden-merito/puestos/P-100/evaluaciones")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroEvaluacion").value(1))
                .andExpect(jsonPath("$[1].numeroEvaluacion").value(2));
    }

    @Test
    void obtieneListaVaciaCuandoElPuestoNoTieneEvaluaciones() throws Exception {
        when(gestorOrdenMerito.obtenerEvaluaciones("P-400"))
                .thenReturn(List.of());

        mockMvc.perform(comoConsultor(get(
                        "/api/orden-merito/puestos/P-400/evaluaciones")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void generaReporteParaLasEvaluacionesSolicitadas() throws Exception {
        when(gestorOrdenMerito.generarReporteOrdenMeritoPorEvaluaciones(
                        "P-100", List.of(1L, 2L)))
                .thenReturn(new ReporteOrdenMeritoDTO(
                        List.of(), List.of(), Map.of("Activo", List.of())));

        mockMvc.perform(comoConsultor(get(
                        "/api/orden-merito/puestos/P-100/reporte")
                        .param("numeroEvaluaciones", "1", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobados").isEmpty());

        verify(gestorOrdenMerito).generarReporteOrdenMeritoPorEvaluaciones(
                "P-100", List.of(1L, 2L));
    }

    @Test
    void devuelveNotFoundParaPuestoInexistente() throws Exception {
        when(gestorOrdenMerito.generarReporteOrdenMeritoParaTodos("P-999"))
                .thenThrow(new PuestoNoEncontradoException("P-999"));

        mockMvc.perform(comoConsultor(get(
                        "/api/orden-merito/puestos/P-999/reporte")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("No se encontró el puesto: P-999"));
    }

    @Test
    void devuelveUnprocessableEntitySiElPuestoNoTieneCompetencias()
            throws Exception {
        when(gestorOrdenMerito.generarReporteOrdenMeritoParaTodos("P-100"))
                .thenThrow(new PuestoSinCompetenciasException());

        mockMvc.perform(comoConsultor(get(
                        "/api/orden-merito/puestos/P-100/reporte")))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail")
                        .value("El puesto no tiene competencias configuradas"));
    }

    private MockHttpServletRequestBuilder comoConsultor(
            MockHttpServletRequestBuilder solicitud) {
        return solicitud.with(user("JPEREZ").roles("CONSULTOR"));
    }
}
