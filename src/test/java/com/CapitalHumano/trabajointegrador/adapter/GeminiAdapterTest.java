package com.CapitalHumano.trabajointegrador.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.CapitalHumano.trabajointegrador.dto.CrearPreguntaRequest;
import com.CapitalHumano.trabajointegrador.dto.PonderacionItemRequest;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.entity.ItemOpcion;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.repository.ItemOpcionDAO;

import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class GeminiAdapterTest {

    private static final String API_URL = "https://example.test/gemini";
    private static final String API_KEY = "secret";

    @Mock
    private ItemOpcionDAO itemOpcionDAO;

    private GeminiAdapter adapter;
    private MockRestServiceServer servidor;
    private ObjectMapper objectMapper;

    @BeforeEach
    void configurarAdapter() {
        adapter = new GeminiAdapter(itemOpcionDAO);
        ReflectionTestUtils.setField(adapter, "apiKey", API_KEY);
        ReflectionTestUtils.setField(adapter, "apiUrl", API_URL);

        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        ReflectionTestUtils.setField(adapter, "restClient", builder.build());

        objectMapper = new ObjectMapper();
    }

    @Test
    void generaPreguntaConDescripcionProvistaYLimitaLosTextos() throws Exception {
        Competencia competencia = Competencia.builder()
                .codigo(3)
                .nombre("Comunicación")
                .descripcion("Describe la comunicación")
                .build();
        Factor factor = Factor.builder()
                .codigo(7)
                .nombre("Escucha")
                .descripcion("Describe la escucha")
                .build();
        OpcionRespuesta opcion = OpcionRespuesta.builder()
                .idOpcionRespuesta(12L)
                .nombre("Escala")
                .build();
        when(itemOpcionDAO
                .findByOpcionRespuestaIdOpcionRespuestaAndOpcionRespuestaEliminadoFalseOrderByOrdenVisualizacionAsc(
                        12L))
                .thenReturn(List.of(
                        ItemOpcion.builder()
                                .idItemOpcion(21L)
                                .descripcion("Muy poco")
                                .build(),
                        ItemOpcion.builder()
                                .idItemOpcion(22L)
                                .descripcion("Mucho")
                                .build()));

        String nombreGenerado = "n".repeat(101);
        String preguntaGenerada = "p".repeat(151);
        String jsonGenerado = objectMapper.writeValueAsString(Map.of(
                "nombre", nombreGenerado,
                "pregunta", preguntaGenerada,
                "descripcion", "Descripción generada por IA",
                "ponderaciones", List.of(
                        Map.of("idItemOpcion", 21L, "ponderacion", 2.5),
                        Map.of("idItemOpcion", 22L, "ponderacion", 7.5))));
        servidor.expect(requestTo(API_URL + "?key=" + API_KEY))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string(allOf(
                        containsString("Conservá exactamente la descripción provista"),
                        containsString("Descripción ingresada por el usuario"),
                        containsString("idItemOpcion: 21"),
                        containsString("idItemOpcion: 22"))))
                .andRespond(withSuccess(respuestaGemini(jsonGenerado),
                        MediaType.APPLICATION_JSON));

        CrearPreguntaRequest resultado = adapter.generarPreguntaIA(
                competencia,
                factor,
                "  Descripción provista por el usuario  ",
                opcion);

        assertThat(resultado.codigoCompetencia()).isEqualTo(3);
        assertThat(resultado.codigoFactor()).isEqualTo(7);
        assertThat(resultado.nombre()).isEqualTo("N".repeat(100));
        assertThat(resultado.pregunta()).isEqualTo("P".repeat(150));
        assertThat(resultado.descripcion())
                .isEqualTo("DESCRIPCIÓN PROVISTA POR EL USUARIO");
        assertThat(resultado.idOpcionRespuesta()).isEqualTo(12L);
        assertThat(resultado.ponderaciones()).containsExactly(
                new PonderacionItemRequest(21L, new BigDecimal("2.5")),
                new PonderacionItemRequest(22L, new BigDecimal("7.5")));
        verify(itemOpcionDAO)
                .findByOpcionRespuestaIdOpcionRespuestaAndOpcionRespuestaEliminadoFalseOrderByOrdenVisualizacionAsc(
                        12L);
        servidor.verify();
    }

    @Test
    void generaDescripcionCuandoNoFueProvista() throws Exception {
        Competencia competencia = Competencia.builder()
                .codigo(3)
                .nombre("Comunicación")
                .descripcion("Describe la comunicación")
                .build();
        Factor factor = Factor.builder()
                .codigo(7)
                .nombre("Escucha")
                .descripcion("Describe la escucha")
                .build();
        OpcionRespuesta opcion = OpcionRespuesta.builder()
                .idOpcionRespuesta(12L)
                .nombre("Escala")
                .build();
        when(itemOpcionDAO
                .findByOpcionRespuestaIdOpcionRespuestaAndOpcionRespuestaEliminadoFalseOrderByOrdenVisualizacionAsc(
                        12L))
                .thenReturn(List.of(
                        ItemOpcion.builder()
                                .idItemOpcion(21L)
                                .descripcion("Muy poco")
                                .build()));

        String descripcionGenerada = "d".repeat(501);
        String jsonGenerado = objectMapper.writeValueAsString(Map.of(
                "nombre", "Nombre",
                "pregunta", "Pregunta",
                "descripcion", descripcionGenerada,
                "ponderaciones", List.of(
                        Map.of("idItemOpcion", 21L, "ponderacion", 10))));
        servidor.expect(requestTo(API_URL + "?key=" + API_KEY))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString(
                        "Generá una descripción clara del objetivo")))
                .andRespond(withSuccess(respuestaGemini(jsonGenerado),
                        MediaType.APPLICATION_JSON));

        CrearPreguntaRequest resultado = adapter.generarPreguntaIA(
                competencia,
                factor,
                null,
                opcion);

        assertThat(resultado.descripcion()).isEqualTo("D".repeat(500));
        servidor.verify();
    }

    @Test
    void convierteErroresDelServicioEnRuntimeException() throws Exception {
        Competencia competencia = Competencia.builder()
                .codigo(3)
                .nombre("Comunicación")
                .descripcion("Describe la comunicación")
                .build();
        Factor factor = Factor.builder()
                .codigo(7)
                .nombre("Escucha")
                .descripcion("Describe la escucha")
                .build();
        OpcionRespuesta opcion = OpcionRespuesta.builder()
                .idOpcionRespuesta(12L)
                .nombre("Escala")
                .build();
        when(itemOpcionDAO
                .findByOpcionRespuestaIdOpcionRespuestaAndOpcionRespuestaEliminadoFalseOrderByOrdenVisualizacionAsc(
                        12L))
                .thenReturn(List.of());
        servidor.expect(requestTo(API_URL + "?key=" + API_KEY))
                .andRespond(withServerError());

        assertThatThrownBy(() -> adapter.generarPreguntaIA(
                competencia,
                factor,
                null,
                opcion))
                .isInstanceOf(RuntimeException.class)
                .hasMessage(
                        "Ocurrió un error al comunicarse con el servicio de IA. "
                                + "Intente nuevamente más tarde")
                .hasCauseInstanceOf(HttpServerErrorException.class);
        servidor.verify();
    }

    private String respuestaGemini(String jsonGenerado) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "candidates", List.of(
                        Map.of("content", Map.of(
                                "parts", List.of(
                                        Map.of("text", jsonGenerado)))))));
    }
}
