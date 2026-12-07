package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.CapitalHumano.trabajointegrador.dto.CompetenciaDetallesDTO;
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
}