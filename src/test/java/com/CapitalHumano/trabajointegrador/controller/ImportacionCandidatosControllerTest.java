package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
import com.CapitalHumano.trabajointegrador.dto.EstadisticasInformeDTO;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.service.GestorImportacionCandidatos;

@WebMvcTest(ImportacionCandidatosController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class ImportacionCandidatosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorImportacionCandidatos gestorImportacionCandidatos;

    @Test
    void importaElArchivoYDevuelveLasEstadisticas() throws Exception {
        MockMultipartFile archivo = archivo("candidatos.csv");
        when(gestorImportacionCandidatos.importarInforme(any()))
                .thenReturn(new EstadisticasInformeDTO(3, 2, 1));

        mockMvc.perform(comoConsultor(multipart("/api/candidatos/importar")
                        .file(archivo)
                        .with(csrf())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidatosCreados").value(3))
                .andExpect(jsonPath("$.candidatosActualizados").value(2))
                .andExpect(jsonPath("$.candidatosEliminados").value(1));

        verify(gestorImportacionCandidatos).importarInforme(any());
    }

    @Test
    void devuelveBadRequestCuandoElArchivoEsInvalido() throws Exception {
        String mensaje = "Faltan columnas en el encabezado: email";
        when(gestorImportacionCandidatos.importarInforme(any()))
                .thenThrow(new IllegalArgumentException(mensaje));

        mockMvc.perform(comoConsultor(multipart("/api/candidatos/importar")
                        .file(archivo("candidatos.csv"))
                        .with(csrf())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void rechazaArchivosQueNoSonCsv() throws Exception {
        mockMvc.perform(comoConsultor(multipart("/api/candidatos/importar")
                        .file(archivo("candidatos.txt"))
                        .with(csrf())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El archivo debe tener extensión .csv."));

        verify(gestorImportacionCandidatos, never()).importarInforme(any());
    }

    @Test
    void sinSesionDevuelve401ProblemDetail() throws Exception {
        mockMvc.perform(multipart("/api/candidatos/importar")
                        .file(archivo("candidatos.csv"))
                        .with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Debe iniciar sesión"));
    }

    @Test
    void candidatoNoPuedeImportarCandidatos() throws Exception {
        mockMvc.perform(multipart("/api/candidatos/importar")
                        .file(archivo("candidatos.csv"))
                        .with(user("99002601").roles("CANDIDATO"))
                        .with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail")
                        .value("No tenés permiso para realizar esta acción"));

        verify(gestorImportacionCandidatos, never()).importarInforme(any());
    }

    private MockMultipartFile archivo(String nombre) {
        return new MockMultipartFile("archivo", nombre, "text/csv",
                "Nro candidato;Apellido\n1;Perez\n".getBytes(StandardCharsets.UTF_8));
    }

    private MockMultipartHttpServletRequestBuilder comoConsultor(
            MockMultipartHttpServletRequestBuilder solicitud) {
        return solicitud.with(user("JPEREZ").roles("CONSULTOR"));
    }
}
