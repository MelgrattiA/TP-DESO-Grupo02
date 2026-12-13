package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.CapitalHumano.trabajointegrador.dto.CrearFactorRequest;
import com.CapitalHumano.trabajointegrador.dto.FactorGestionDTO;
import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.service.GestorFactor;

@WebMvcTest(FactorController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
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
                        .with(user("JPEREZ").roles("CONSULTOR"))
                        .param("competencia", "Análisis")
                        .param("factor", "lógico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value(12))
                .andExpect(jsonPath("$[0].nombre").value("Análisis lógico"))
                .andExpect(jsonPath("$[0].competencia").value("Análisis"));
    }

    @Test
    void candidatoNoPuedeConsultarFactores() throws Exception {
        mockMvc.perform(get("/api/factores")
                        .with(user("99002601").roles("CANDIDATO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void obtieneOrdenesDisponiblesComoConsultor() throws Exception {
        when(gestorFactor.obtenerOrdenesDisponibles(3)).thenReturn(List.of(1, 3));

        mockMvc.perform(get("/api/factores/competencias/3/ordenes-disponibles")
                        .with(user("JPEREZ").roles("CONSULTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(1))
                .andExpect(jsonPath("$[1]").value(3));
    }

    @Test
    void creaFactorComoConsultor() throws Exception {
        when(gestorFactor.crearFactor(new CrearFactorRequest(
                12, "FACTOR NUEVO", "DESCRIPCION", 3, 1)))
                .thenReturn(new FactorGestionDTO(
                        12, "FACTOR NUEVO", "DESCRIPCION", 1, 3, "Análisis"));

        mockMvc.perform(post("/api/factores")
                        .with(user("JPEREZ").roles("CONSULTOR"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": 12,
                                  "nombre": "factor nuevo",
                                  "descripcion": "descripcion",
                                  "codigoCompetencia": 3,
                                  "nroOrden": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value(12));
    }

    @Test
    void devuelveErroresDeTodosLosCamposObligatorios() throws Exception {
        mockMvc.perform(post("/api/factores")
                        .with(user("JPEREZ").roles("CONSULTOR"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.descripcion").exists())
                .andExpect(jsonPath("$.errores.codigoCompetencia").exists())
                .andExpect(jsonPath("$.errores.nroOrden").exists());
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
