package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.service.GestorPuesto;

@WebMvcTest(PuestoController.class)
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

        mockMvc.perform(get("/api/puestos")
                        .param("codigo", "A")
                        .param("nombre", "puesto")
                        .param("empresa", "empresa"))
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

        mockMvc.perform(get("/api/puestos"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(mensaje));

        verify(gestorPuesto).buscarPuestos(null, null, null);
    }
}
