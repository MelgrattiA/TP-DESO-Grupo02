package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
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

    private MockHttpServletRequestBuilder comoConsultor(
            MockHttpServletRequestBuilder solicitud) {
        return solicitud.with(user("JPEREZ").roles("CONSULTOR"));
    }
}
