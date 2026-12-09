package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.CapitalHumano.trabajointegrador.dto.FactorGestionDTO;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.service.GestorFactor;

@WebMvcTest(FactorController.class)
@Import(ApiExceptionHandler.class)
class FactorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorFactor gestorFactor;

    @Test
    void buscaFactoresYDevuelveDatosParaLaGrilla() throws Exception {
        when(gestorFactor.buscarFactores("Análisis", "lógico"))
                .thenReturn(List.of(factor()));

        mockMvc.perform(get("/api/factores")
                        .param("competencia", "Análisis")
                        .param("factor", "lógico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value(12))
                .andExpect(jsonPath("$[0].nombre").value("Análisis lógico"))
                .andExpect(jsonPath("$[0].competencia").value("Análisis"));
    }

    private FactorGestionDTO factor() {
        return new FactorGestionDTO(
                12,
                "Análisis lógico",
                "Descripción",
                1,
                3,
                "Análisis");
    }
}
