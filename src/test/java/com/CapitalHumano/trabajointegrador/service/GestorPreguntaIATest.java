package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.CapitalHumano.trabajointegrador.adapter.AsistenteIA;
import com.CapitalHumano.trabajointegrador.dto.CrearPreguntaRequest;
import com.CapitalHumano.trabajointegrador.dto.PonderacionItemRequest;
import com.CapitalHumano.trabajointegrador.dto.PreguntaIAEntradaDTO;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.FactorDAO;
import com.CapitalHumano.trabajointegrador.repository.ItemOpcionDAO;
import com.CapitalHumano.trabajointegrador.repository.OpcionRespuestaDAO;
import com.CapitalHumano.trabajointegrador.repository.PonderacionItemDAO;
import com.CapitalHumano.trabajointegrador.repository.PreguntaDAO;

@ExtendWith(MockitoExtension.class)
class GestorPreguntaIATest {

    @Mock
    private PreguntaDAO preguntaDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private OpcionRespuestaDAO opcionRespuestaDAO;

    @Mock
    private ItemOpcionDAO itemOpcionDAO;

    @Mock
    private PonderacionItemDAO ponderacionItemDAO;

    @Mock
    private AsistenteIA asistenteIA;

    @InjectMocks
    private GestorPregunta gestorPregunta;

    @Test
    void generaPreguntaIAConDatosValidos() {
        Competencia competencia = Competencia.builder()
                .codigo(3)
                .nombre("Comunicación")
                .build();
        Factor factor = Factor.builder()
                .codigo(7)
                .nombre("Escucha")
                .build();
        OpcionRespuesta opcion = OpcionRespuesta.builder()
                .idOpcionRespuesta(12L)
                .nombre("Escala")
                .build();
        PreguntaIAEntradaDTO dto = new PreguntaIAEntradaDTO(
                3,
                7,
                "Descripción provista",
                12L);
        CrearPreguntaRequest esperada = new CrearPreguntaRequest(
                3,
                7,
                "Nombre",
                "Pregunta",
                "Descripción",
                12L,
                List.of(new PonderacionItemRequest(
                        21L,
                        new BigDecimal("10"))));
        when(competenciaDAO.findById(3)).thenReturn(Optional.of(competencia));
        when(factorDAO.findById(7)).thenReturn(Optional.of(factor));
        when(opcionRespuestaDAO.findById(12L)).thenReturn(Optional.of(opcion));
        when(asistenteIA.generarPreguntaIA(
                competencia,
                factor,
                "Descripción provista",
                opcion))
                .thenReturn(esperada);

        CrearPreguntaRequest resultado = gestorPregunta.generarPreguntaIA(dto);

        assertThat(resultado).isSameAs(esperada);
        verify(competenciaDAO).findById(3);
        verify(factorDAO).findById(7);
        verify(opcionRespuestaDAO).findById(12L);
        verify(asistenteIA).generarPreguntaIA(
                competencia,
                factor,
                "Descripción provista",
                opcion);
    }

    @Test
    void rechazaEntradaNula() {
        assertThatThrownBy(() -> gestorPregunta.generarPreguntaIA(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(
                        "Debe completar todos los datos obligatorios para generar la pregunta");

        verifyNoInteractions(
                competenciaDAO,
                factorDAO,
                opcionRespuestaDAO,
                asistenteIA);
    }

    @Test
    void rechazaCompetenciaNoIndicada() {
        PreguntaIAEntradaDTO dto = new PreguntaIAEntradaDTO(
                null,
                7,
                "Descripción",
                12L);

        assertThatThrownBy(() -> gestorPregunta.generarPreguntaIA(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Debe indicar una competencia");

        verifyNoInteractions(
                competenciaDAO,
                factorDAO,
                opcionRespuestaDAO,
                asistenteIA);
    }

    @Test
    void rechazaFactorNoIndicado() {
        PreguntaIAEntradaDTO dto = new PreguntaIAEntradaDTO(
                3,
                null,
                "Descripción",
                12L);

        assertThatThrownBy(() -> gestorPregunta.generarPreguntaIA(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Debe indicar un factor");

        verifyNoInteractions(
                competenciaDAO,
                factorDAO,
                opcionRespuestaDAO,
                asistenteIA);
    }

    @Test
    void rechazaOpcionRespuestaNoIndicada() {
        PreguntaIAEntradaDTO dto = new PreguntaIAEntradaDTO(
                3,
                7,
                "Descripción",
                null);

        assertThatThrownBy(() -> gestorPregunta.generarPreguntaIA(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Debe indicar una opción de respuesta");

        verifyNoInteractions(
                competenciaDAO,
                factorDAO,
                opcionRespuestaDAO,
                asistenteIA);
    }
}
