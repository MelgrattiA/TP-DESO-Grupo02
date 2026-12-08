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

import com.CapitalHumano.trabajointegrador.dto.CompetenciaDetallesDTO;
import com.CapitalHumano.trabajointegrador.dto.CrearCompetenciaRequest;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;

@ExtendWith(MockitoExtension.class)
class GestorCompetenciaTest {

        @Mock
        private CompetenciaDAO competenciaDAO;

        @InjectMocks
        private GestorCompetencia gestorCompetencia;

        @Test
        void buscarCompetenciasNormalizaNombreYDevuelveDtos() {
                Competencia competencia = Competencia.builder()
                                .codigo(10)
                                .nombre("Analisis")
                                .descripcion("Analisis y resolucion de problemas")
                                .eliminado(false)
                                .build();

                when(competenciaDAO.buscarCompetencias(10, "%ana%"))
                                .thenReturn(List.of(competencia));

                List<CompetenciaDetallesDTO> resultado = gestorCompetencia.buscarCompetencias(10, "  ANA  ");

                assertThat(resultado).containsExactly(
                                new CompetenciaDetallesDTO(
                                                10,
                                                "Analisis",
                                                "Analisis y resolucion de problemas"));
                verify(competenciaDAO).buscarCompetencias(10, "%ana%");
        }

        @Test
        void buscarCompetenciasConFiltrosVaciosEnviaNullAlDao() {
                when(competenciaDAO.buscarCompetencias(null, null))
                                .thenReturn(List.of());

                List<CompetenciaDetallesDTO> resultado = gestorCompetencia.buscarCompetencias(null, "   ");

                assertThat(resultado).isEmpty();
                verify(competenciaDAO).buscarCompetencias(null, null);
        }

        @Test
        void buscarCompetenciasRechazaCodigoNoPositivo() {
                assertThatThrownBy(() -> gestorCompetencia.buscarCompetencias(0, "ana"))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessage("El código de competencia debe ser mayor a cero.");

                assertThatThrownBy(() -> gestorCompetencia.buscarCompetencias(-5, null))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessage("El código de competencia debe ser mayor a cero.");

                verifyNoInteractions(competenciaDAO);
        }

        @Test
        void crearCompetenciaGuardaConEliminadoFalseYDevuelveDto() {
                CrearCompetenciaRequest solicitud = new CrearCompetenciaRequest(20, "  Comunicación  ",
                                "  Expresión clara  ");

                when(competenciaDAO.existsById(20)).thenReturn(false);
                when(competenciaDAO.existeActivaPorNombreNormalizado("COMUNICACIÓN"))
                                .thenReturn(false);
                when(competenciaDAO.saveAndFlush(any(Competencia.class)))
                                .thenAnswer(invocacion -> invocacion.getArgument(0));

                CompetenciaDetallesDTO resultado = gestorCompetencia.crearCompetencia(solicitud);

                ArgumentCaptor<Competencia> captor = ArgumentCaptor.forClass(Competencia.class);
                verify(competenciaDAO).saveAndFlush(captor.capture());

                Competencia guardada = captor.getValue();
                assertThat(guardada.getCodigo()).isEqualTo(20);
                assertThat(guardada.getNombre()).isEqualTo("Comunicación");
                assertThat(guardada.getDescripcion()).isEqualTo("Expresión clara");
                assertThat(guardada.getEliminado()).isFalse();

                assertThat(resultado).isEqualTo(
                                new CompetenciaDetallesDTO(20, "Comunicación", "Expresión clara"));
        }

        @Test
        void crearCompetenciaRechazaCodigoDuplicado() {
                CrearCompetenciaRequest solicitud = new CrearCompetenciaRequest(10, "Nueva competencia", null);

                when(competenciaDAO.existsById(10)).thenReturn(true);

                assertThatThrownBy(() -> gestorCompetencia.crearCompetencia(solicitud))
                                .isInstanceOf(IllegalStateException.class)
                                .hasMessage("Ya existe una competencia con el código 10.");

                verify(competenciaDAO, never()).saveAndFlush(any());
        }

        @Test
        void crearCompetenciaRechazaNombreActivoDuplicado() {
                CrearCompetenciaRequest solicitud = new CrearCompetenciaRequest(21, "  Analisis ", "Descripcion");

                when(competenciaDAO.existsById(21)).thenReturn(false);
                when(competenciaDAO.existeActivaPorNombreNormalizado("ANALISIS"))
                                .thenReturn(true);

                assertThatThrownBy(() -> gestorCompetencia.crearCompetencia(solicitud))
                                .isInstanceOf(IllegalStateException.class)
                                .hasMessage("Ya existe una competencia activa con el nombre indicado.");

                verify(competenciaDAO, never()).saveAndFlush(any());
        }

        @Test
        void crearCompetenciaRechazaSolicitudInvalida() {
                assertThatThrownBy(() -> gestorCompetencia.crearCompetencia(null))
                                .isInstanceOf(IllegalArgumentException.class);

                assertThatThrownBy(() -> gestorCompetencia.crearCompetencia(
                                new CrearCompetenciaRequest(0, "Valida", null)))
                                .isInstanceOf(IllegalArgumentException.class);

                assertThatThrownBy(() -> gestorCompetencia.crearCompetencia(
                                new CrearCompetenciaRequest(22, "   ", null)))
                                .isInstanceOf(IllegalArgumentException.class);

                verifyNoInteractions(competenciaDAO);
        }
}