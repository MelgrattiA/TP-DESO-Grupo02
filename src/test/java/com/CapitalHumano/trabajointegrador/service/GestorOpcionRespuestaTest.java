package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.CapitalHumano.trabajointegrador.dto.ItemOpcionRespuestaRequestDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaBusquedaDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaRequestDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaResponseDTO;
import com.CapitalHumano.trabajointegrador.entity.ItemOpcion;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.repository.ItemOpcionDAO;
import com.CapitalHumano.trabajointegrador.repository.OpcionRespuestaDAO;

@ExtendWith(MockitoExtension.class)
class GestorOpcionRespuestaTest {

    @Mock
    private OpcionRespuestaDAO opcionRespuestaDAO;

    @Mock
    private ItemOpcionDAO itemOpcionDAO;

    @InjectMocks
    private GestorOpcionRespuesta gestorOpcionRespuesta;

    @Test
    void busquedaSinNombreDevuelveTodasLasOpcionesActivas() {
        when(opcionRespuestaDAO.findByEliminadoFalseOrderByIdOpcionRespuestaAsc())
                .thenReturn(List.of(opcion("SÍ/NO", "Respuesta binaria")));

        List<OpcionRespuestaBusquedaDTO> resultado =
                gestorOpcionRespuesta.buscarOpcionRespuesta("  ");

        assertThat(resultado)
                .extracting(OpcionRespuestaBusquedaDTO::getNombre)
                .containsExactly("SÍ/NO");
        assertThat(resultado)
                .extracting(OpcionRespuestaBusquedaDTO::getDescripcion)
                .containsExactly("Respuesta binaria");
    }

    @Test
    void busquedaPorNombreUsaElCriterioContieneSinDistinguirMayusculas() {
        when(opcionRespuestaDAO
                .findByNombreContainingIgnoreCaseAndEliminadoFalseOrderByIdOpcionRespuestaAsc(
                        "Likert"))
                .thenReturn(List.of(opcion("Escala Likert", "Cinco niveles")));

        List<OpcionRespuestaBusquedaDTO> resultado =
                gestorOpcionRespuesta.buscarOpcionRespuesta(" Likert ");

        assertThat(resultado)
                .extracting(OpcionRespuestaBusquedaDTO::getNombre)
                .containsExactly("Escala Likert");
        assertThat(resultado)
                .extracting(OpcionRespuestaBusquedaDTO::getDescripcion)
                .containsExactly("Cinco niveles");
    }

    @Test
    void altaNormalizaYGuardaLaOpcionYSusItems() {
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoFalse("sí/no"))
                .thenReturn(List.of());
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoTrue("sí/no"))
                .thenReturn(List.of());
        when(opcionRespuestaDAO.save(any(OpcionRespuesta.class)))
                .thenAnswer(invocacion -> {
                    OpcionRespuesta guardada = invocacion.getArgument(0);
                    guardada.setIdOpcionRespuesta(15L);
                    return guardada;
                });

        OpcionRespuestaResponseDTO resultado =
                gestorOpcionRespuesta.crearOpcionRespuesta(
                        new OpcionRespuestaRequestDTO(
                                " sí/no ",
                                " respuesta binaria ",
                                List.of(
                                        new ItemOpcionRespuestaRequestDTO(2, " No "),
                                        new ItemOpcionRespuestaRequestDTO(1, " Sí "))));

        assertThat(resultado.getIdOpcionRespuesta()).isEqualTo(15L);
        assertThat(resultado.getNombre()).isEqualTo("SÍ/NO");
        assertThat(resultado.getDescripcion()).isEqualTo("RESPUESTA BINARIA");

        ArgumentCaptor<OpcionRespuesta> opcionCaptor =
                ArgumentCaptor.forClass(OpcionRespuesta.class);
        verify(opcionRespuestaDAO).save(opcionCaptor.capture());
        assertThat(opcionCaptor.getValue().getEliminado()).isFalse();

        ArgumentCaptor<ItemOpcion> itemCaptor =
                ArgumentCaptor.forClass(ItemOpcion.class);
        verify(itemOpcionDAO, org.mockito.Mockito.times(2))
                .save(itemCaptor.capture());
        assertThat(itemCaptor.getAllValues())
                .extracting(ItemOpcion::getOrdenVisualizacion)
                .containsExactly(2, 1);
        assertThat(itemCaptor.getAllValues())
                .extracting(ItemOpcion::getDescripcion)
                .containsExactly("NO", "SÍ");
        assertThat(itemCaptor.getAllValues())
                .allSatisfy(item -> assertThat(item.getOpcionRespuesta())
                        .isSameAs(opcionCaptor.getValue()));
    }

    @Test
    void altaRechazaUnNombreYaActivoAntesDeGuardar() {
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoFalse("sí/no"))
                .thenReturn(List.of(opcion("SÍ/NO", "Respuesta binaria")));

        assertThatThrownBy(() -> gestorOpcionRespuesta.crearOpcionRespuesta(
                solicitudValida(" sí/no ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mismo nombre");

        verifyNoInteractions(itemOpcionDAO);
    }

    @Test
    void altaRechazaUnNombreEliminadoYSolicitaRestaurarlo() {
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoFalse("sí/no"))
                .thenReturn(List.of());
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoTrue("sí/no"))
                .thenReturn(List.of(opcion("SÍ/NO", "Respuesta binaria")));

        assertThatThrownBy(() -> gestorOpcionRespuesta.crearOpcionRespuesta(
                solicitudValida(" sí/no ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Restaurarla");

        verify(opcionRespuestaDAO, never()).save(any(OpcionRespuesta.class));
        verifyNoInteractions(itemOpcionDAO);
    }

    @Test
    void altaRechazaDescripcionesDeItemsDuplicadasSinGuardar() {
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoFalse("Escala"))
                .thenReturn(List.of());
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoTrue("Escala"))
                .thenReturn(List.of());

        assertThatThrownBy(() -> gestorOpcionRespuesta.crearOpcionRespuesta(
                new OpcionRespuestaRequestDTO(
                        "Escala",
                        "Descripción",
                        List.of(
                                new ItemOpcionRespuestaRequestDTO(1, " Medio "),
                                new ItemOpcionRespuestaRequestDTO(2, "medio")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no pueden repetirse");

        verifyNoInteractions(itemOpcionDAO);
    }

    @Test
    void altaRechazaOrdenesQueNoFormanUnaSecuenciaCompleta() {
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoFalse("Escala"))
                .thenReturn(List.of());
        when(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoTrue("Escala"))
                .thenReturn(List.of());

        assertThatThrownBy(() -> gestorOpcionRespuesta.crearOpcionRespuesta(
                new OpcionRespuestaRequestDTO(
                        "Escala",
                        "Descripción",
                        List.of(
                                new ItemOpcionRespuestaRequestDTO(1, "Bajo"),
                                new ItemOpcionRespuestaRequestDTO(3, "Alto")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("entre 1 y 2");

        verifyNoInteractions(itemOpcionDAO);
    }

    private OpcionRespuestaRequestDTO solicitudValida(String nombre) {
        return new OpcionRespuestaRequestDTO(
                nombre,
                "Descripción",
                List.of(new ItemOpcionRespuestaRequestDTO(1, "Sí")));
    }

    private OpcionRespuesta opcion(String nombre, String descripcion) {
        return OpcionRespuesta.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .eliminado(false)
                .build();
    }
}
