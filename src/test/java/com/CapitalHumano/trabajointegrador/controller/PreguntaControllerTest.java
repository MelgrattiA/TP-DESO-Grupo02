package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.CapitalHumano.trabajointegrador.config.SecurityConfig;
import com.CapitalHumano.trabajointegrador.dto.CandidatoRestauracionPreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.ConflictoPreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.FactorCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.ItemOpcionCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.PonderacionItemResponseDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaCreadaDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaDetalleDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaEliminadaRestaurableDTO;
import com.CapitalHumano.trabajointegrador.exception.ApiExceptionHandler;
import com.CapitalHumano.trabajointegrador.exception.PreguntaConflictoException;
import com.CapitalHumano.trabajointegrador.exception.PreguntaNoEncontradaException;
import com.CapitalHumano.trabajointegrador.exception.RecursoCatalogoNoEncontradoException;
import com.CapitalHumano.trabajointegrador.service.GestorPregunta;

@WebMvcTest(PreguntaController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class PreguntaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestorPregunta gestorPregunta;

    @Test
    void creaPreguntaYDevuelve201() throws Exception {
        when(gestorPregunta.crearPregunta(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new PreguntaCreadaDTO(
                        41,
                        3,
                        7,
                        "PREGUNTA",
                        "¿TEXTO?",
                        null,
                        12L,
                        List.of(new PonderacionItemResponseDTO(
                                18L,
                                "SI",
                                1,
                                new BigDecimal("10.00")))));

        mockMvc.perform(comoConsultor(post("/api/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value(41))
                .andExpect(jsonPath("$.nombre").value("PREGUNTA"))
                .andExpect(jsonPath("$.ponderaciones[0].ponderacion")
                        .value(10.00));
    }

    @Test
    void obtieneDetalleDePreguntaParaPrecargarEdicion() throws Exception {
        when(gestorPregunta.obtenerDetallePregunta(41))
                .thenReturn(new PreguntaDetalleDTO(
                        41,
                        3,
                        "COMPETENCIA",
                        7,
                        "FACTOR",
                        "NOMBRE",
                        "TEXTO",
                        "DESCRIPCIÓN",
                        12L,
                        "OPCIÓN",
                        List.of(new PonderacionItemResponseDTO(
                                18L,
                                "SI",
                                1,
                                new BigDecimal("10.00")))));

        mockMvc.perform(comoConsultor(get("/api/preguntas/41")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(41))
                .andExpect(jsonPath("$.competencia").value("COMPETENCIA"))
                .andExpect(jsonPath("$.factor").value("FACTOR"))
                .andExpect(jsonPath("$.nombre").value("NOMBRE"))
                .andExpect(jsonPath("$.pregunta").value("TEXTO"))
                .andExpect(jsonPath("$.descripcion").value("DESCRIPCIÓN"))
                .andExpect(jsonPath("$.idOpcionRespuesta").value(12))
                .andExpect(jsonPath("$.nombreOpcionRespuesta").value("OPCIÓN"))
                .andExpect(jsonPath("$.ponderaciones[0].descripcion").value("SI"))
                .andExpect(jsonPath("$.ponderaciones[0].ordenVisualizacion")
                        .value(1));
    }

    @Test
    void modificaPreguntaPorCodigoYDevuelve200() throws Exception {
        when(gestorPregunta.modificarPregunta(any(), org.mockito.ArgumentMatchers.eq(41)))
                .thenReturn(new PreguntaCreadaDTO(
                        41,
                        3,
                        7,
                        "NOMBRE MODIFICADO",
                        "TEXTO MODIFICADO",
                        null,
                        12L,
                        List.of(new PonderacionItemResponseDTO(
                                18L,
                                "SI",
                                1,
                                new BigDecimal("10.00")))));

        mockMvc.perform(comoConsultor(put("/api/preguntas/41")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(41))
                .andExpect(jsonPath("$.nombre").value("NOMBRE MODIFICADO"));

        verify(gestorPregunta).modificarPregunta(any(), org.mockito.ArgumentMatchers.eq(41));
    }

    @Test
    void duplicadoEliminadoDevuelveConflictoSinOfrecerRestauracion()
            throws Exception {
        when(gestorPregunta.modificarPregunta(any(), org.mockito.ArgumentMatchers.eq(41)))
                .thenThrow(new PreguntaConflictoException(
                        new ConflictoPreguntaDTO(
                                "PREGUNTA_DUPLICADA_ELIMINADA",
                                "TEXTO",
                                "Ya existe una pregunta eliminada coincidente por TEXTO",
                                null)));

        mockMvc.perform(comoConsultor(put("/api/preguntas/41")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo")
                        .value("PREGUNTA_DUPLICADA_ELIMINADA"))
                .andExpect(jsonPath("$.campoCoincidencia").value("TEXTO"))
                .andExpect(jsonPath("$.restauracion").doesNotExist());
    }

    @Test
    void requestInvalidoDevuelveErroresBeanValidationPorCampo()
            throws Exception {
        mockMvc.perform(comoConsultor(post("/api/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoCompetencia": 3,
                                  "codigoFactor": 7,
                                  "nombre": " ",
                                  "pregunta": "¿TEXTO?",
                                  "idOpcionRespuesta": 12,
                                  "ponderaciones": []
                                }
                                """)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.nombre").isArray())
                .andExpect(jsonPath("$.errores.ponderaciones").isArray());
    }

    @Test
    void conflictoDeAltaDevuelve409ConCandidatosDeRestauracion()
            throws Exception {
        CandidatoRestauracionPreguntaDTO candidato =
                new CandidatoRestauracionPreguntaDTO(
                        22,
                        3,
                        7,
                        "PREGUNTA",
                        "¿TEXTO?",
                        null,
                        12L,
                        "OPCIÓN",
                        List.of(new PonderacionItemResponseDTO(
                                18L,
                                "SI",
                                1,
                                new BigDecimal("10.00"))));
        PreguntaEliminadaRestaurableDTO restauracion =
                new PreguntaEliminadaRestaurableDTO(
                        List.of(candidato),
                        "NOMBRE",
                        "Requiere restauración");
        when(gestorPregunta.crearPregunta(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new PreguntaConflictoException(
                        new ConflictoPreguntaDTO(
                                "PREGUNTA_REQUIERE_RESTAURACION",
                                "NOMBRE",
                                "Requiere restauración",
                                restauracion)));

        mockMvc.perform(comoConsultor(post("/api/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo")
                        .value("PREGUNTA_REQUIERE_RESTAURACION"))
                .andExpect(jsonPath("$.campoCoincidencia").value("NOMBRE"))
                .andExpect(jsonPath("$.restauracion.candidatos[0].codigo")
                        .value(22));
    }

    @Test
    void restauraPreguntaYDevuelve200() throws Exception {
        when(gestorPregunta.restaurarPregunta(22))
                .thenReturn(new CandidatoRestauracionPreguntaDTO(
                        22,
                        3,
                        7,
                        "PREGUNTA",
                        "¿TEXTO?",
                        null,
                        12L,
                        "OPCIÓN",
                        List.of()));

        mockMvc.perform(comoConsultor(post("/api/preguntas/22/restaurar")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(22))
                .andExpect(jsonPath("$.idOpcionRespuesta").value(12));
    }

    @Test
    void eliminaPreguntaComoConsultorYDevuelveLaRespuestaDelServicio()
            throws Exception {
        when(gestorPregunta.eliminarPreguntaLogicamente(
                any(PreguntaDTO.class),
                any(Authentication.class)))
                .thenReturn("PREGUNTA");

        mockMvc.perform(comoConsultor(post("/api/preguntas/eliminar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "competencia": "COMPETENCIA",
                                  "factor": "FACTOR",
                                  "pregunta": "PREGUNTA"
                                }
                                """)))
                .andExpect(status().isOk())
                .andExpect(content().string("PREGUNTA"));

        verify(gestorPregunta).eliminarPreguntaLogicamente(
                argThat(pregunta -> pregunta.getCompetencia()
                        .equals("COMPETENCIA")
                        && pregunta.getFactor().equals("FACTOR")
                        && pregunta.getPregunta().equals("PREGUNTA")),
                argThat(autor -> autor.getName().equals("JPEREZ")));
    }

    @Test
    void preguntaInexistenteDevuelve404() throws Exception {
        when(gestorPregunta.restaurarPregunta(999))
                .thenThrow(new PreguntaNoEncontradaException(999));

        mockMvc.perform(comoConsultor(post("/api/preguntas/999/restaurar")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("La pregunta no existe; código: 999"));
    }

    @Test
    void preguntaYaRestauradaDevuelve409() throws Exception {
        when(gestorPregunta.restaurarPregunta(22))
                .thenThrow(new PreguntaConflictoException(
                        new ConflictoPreguntaDTO(
                                "PREGUNTA_YA_RESTAURADA",
                                "ESTADO",
                                "La pregunta ya fue restaurada",
                                null)));

        mockMvc.perform(comoConsultor(post("/api/preguntas/22/restaurar")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo")
                        .value("PREGUNTA_YA_RESTAURADA"));
    }

    @Test
    void conservaLaBusquedaExistenteDelCu20() throws Exception {
        when(gestorPregunta.buscarPreguntas("Competencia", null, "texto"))
                .thenReturn(List.of(
                        new PreguntaDTO("Competencia", "Factor", "Pregunta")));

        mockMvc.perform(comoConsultor(get("/api/preguntas")
                        .param("competencia", "Competencia")
                        .param("pregunta", "texto")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].competencia").value("Competencia"))
                .andExpect(jsonPath("$[0].factor").value("Factor"))
                .andExpect(jsonPath("$[0].pregunta").value("Pregunta"));
    }

    @Test
    void obtieneCompetenciasDelCatalogo() throws Exception {
        when(gestorPregunta.listarCompetenciasDisponibles())
                .thenReturn(List.of(new CompetenciaCatalogoDTO(
                        3,
                        "COMPETENCIA")));

        mockMvc.perform(comoConsultor(get("/api/preguntas/competencias")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value(3))
                .andExpect(jsonPath("$[0].nombre").value("COMPETENCIA"));
    }

    @Test
    void obtieneFactoresDelCatalogo() throws Exception {
        when(gestorPregunta.listarFactoresDisponibles(3))
                .thenReturn(List.of(
                        new FactorCatalogoDTO(7, "FACTOR 1", 1),
                        new FactorCatalogoDTO(8, "FACTOR 2", 2)));

        mockMvc.perform(comoConsultor(
                        get("/api/preguntas/competencias/3/factores")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value(7))
                .andExpect(jsonPath("$[0].nombre").value("FACTOR 1"))
                .andExpect(jsonPath("$[0].nroOrden").value(1))
                .andExpect(jsonPath("$[1].nroOrden").value(2));
    }

    @Test
    void obtieneOpcionesDeRespuestaDelCatalogo() throws Exception {
        when(gestorPregunta.listarOpcionesRespuestaDisponibles())
                .thenReturn(List.of(new OpcionRespuestaCatalogoDTO(
                        12L,
                        "OPCIÓN")));

        mockMvc.perform(comoConsultor(get("/api/preguntas/opciones-respuesta")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idOpcionRespuesta").value(12))
                .andExpect(jsonPath("$[0].nombre").value("OPCIÓN"));
    }

    @Test
    void obtieneItemsDeOpcionOrdenados() throws Exception {
        when(gestorPregunta.listarItemsDisponibles(12L))
                .thenReturn(List.of(
                        new ItemOpcionCatalogoDTO(21L, "PRIMERO", 1),
                        new ItemOpcionCatalogoDTO(22L, "SEGUNDO", 2)));

        mockMvc.perform(comoConsultor(
                        get("/api/preguntas/opciones-respuesta/12/items")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idItemOpcion").value(21))
                .andExpect(jsonPath("$[0].descripcion").value("PRIMERO"))
                .andExpect(jsonPath("$[0].ordenVisualizacion").value(1))
                .andExpect(jsonPath("$[1].ordenVisualizacion").value(2));
    }

    @Test
    void catalogosSinResultadosDevuelvenListasVacias() throws Exception {
        when(gestorPregunta.listarCompetenciasDisponibles()).thenReturn(List.of());
        when(gestorPregunta.listarFactoresDisponibles(3)).thenReturn(List.of());
        when(gestorPregunta.listarOpcionesRespuestaDisponibles())
                .thenReturn(List.of());
        when(gestorPregunta.listarItemsDisponibles(12L)).thenReturn(List.of());

        mockMvc.perform(comoConsultor(get("/api/preguntas/competencias")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(comoConsultor(
                        get("/api/preguntas/competencias/3/factores")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(comoConsultor(get("/api/preguntas/opciones-respuesta")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(comoConsultor(
                        get("/api/preguntas/opciones-respuesta/12/items")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void padreDeFactoresNoDisponibleDevuelve404() throws Exception {
        when(gestorPregunta.listarFactoresDisponibles(999))
                .thenThrow(new RecursoCatalogoNoEncontradoException(
                        "la competencia",
                        999));

        mockMvc.perform(comoConsultor(
                        get("/api/preguntas/competencias/999/factores")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void padreDeItemsNoDisponibleDevuelve404() throws Exception {
        when(gestorPregunta.listarItemsDisponibles(999L))
                .thenThrow(new RecursoCatalogoNoEncontradoException(
                        "la opción de respuesta",
                        999L));

        mockMvc.perform(comoConsultor(
                        get("/api/preguntas/opciones-respuesta/999/items")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private String requestValido() {
        return """
                {
                  "codigoCompetencia": 3,
                  "codigoFactor": 7,
                  "nombre": "PREGUNTA",
                  "pregunta": "¿TEXTO?",
                  "descripcion": null,
                  "idOpcionRespuesta": 12,
                  "ponderaciones": [
                    {
                      "idItemOpcion": 18,
                      "ponderacion": 10
                    }
                  ]
                }
                """;
    }

    private MockHttpServletRequestBuilder comoConsultor(
            MockHttpServletRequestBuilder solicitud) {
        return solicitud.with(user("JPEREZ").roles("CONSULTOR"))
                .with(csrf());
    }
}
