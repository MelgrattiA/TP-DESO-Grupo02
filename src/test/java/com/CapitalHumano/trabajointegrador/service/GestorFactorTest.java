package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.CapitalHumano.trabajointegrador.dto.FactorGestionDTO;
import com.CapitalHumano.trabajointegrador.dto.CrearFactorRequest;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.FactorDAO;

@ExtendWith(MockitoExtension.class)
class GestorFactorTest {

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    @InjectMocks
    private GestorFactor gestorFactor;

    @Test
    void buscaFactoresPorFiltrosParcialesYDevuelveDatosDeCompetencia() {
        Competencia competencia = competencia(3, "Análisis");
        when(factorDAO.buscarFactores("%análisis%", "%lógico%"))
                .thenReturn(List.of(factor(21, "Análisis lógico", competencia)));

        assertThat(gestorFactor.buscarFactores(" Análisis ", " LÓGICO "))
                .containsExactly(
                        new FactorGestionDTO(
                                21,
                                "Análisis lógico",
                                "Descripción",
                                1,
                                3,
                                "Análisis"));
    }

    @Test
    void rechazaBusquedaSinCriterios() {
        assertThatThrownBy(() -> gestorFactor.buscarFactores(" ", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("criterio");
    }

    @Test
    void creaFactorNormalizandoLiteralesYConElOrdenSeleccionado() {
        Competencia competencia = competencia(3, "Análisis");
        when(competenciaDAO.buscarActivaPorCodigoParaActualizar(3))
                .thenReturn(java.util.Optional.of(competencia));
        when(factorDAO.existsById(21)).thenReturn(false);
        when(factorDAO.existeActivoPorNombreNormalizado("FACTOR NUEVO"))
                .thenReturn(false);
        when(factorDAO.existsByCompetenciaCodigoAndNroOrden(3, 2)).thenReturn(false);
        when(factorDAO.save(any(Factor.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        FactorGestionDTO creado = gestorFactor.crearFactor(
                new CrearFactorRequest(21, "  Factor Nuevo ", "  detalle  ", 3, 2));

        assertThat(creado.nombre()).isEqualTo("FACTOR NUEVO");
        assertThat(creado.descripcion()).isEqualTo("DETALLE");
        assertThat(creado.nroOrden()).isEqualTo(2);
        verify(factorDAO).save(any(Factor.class));
    }

    @Test
    void rechazaNumeroDeOrdenYaOcupado() {
        Competencia competencia = competencia(3, "Análisis");
        when(competenciaDAO.buscarActivaPorCodigoParaActualizar(3))
                .thenReturn(java.util.Optional.of(competencia));
        when(factorDAO.existsById(21)).thenReturn(false);
        when(factorDAO.existeActivoPorNombreNormalizado("FACTOR NUEVO"))
                .thenReturn(false);
        when(factorDAO.existsByCompetenciaCodigoAndNroOrden(3, 2)).thenReturn(true);

        assertThatThrownBy(() -> gestorFactor.crearFactor(
                new CrearFactorRequest(21, "Factor Nuevo", "Detalle", 3, 2)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("orden");
    }

    @Test
    void listaSoloLosNumerosDeOrdenLibresIncluyendoElSiguiente() {
        Competencia competencia = competencia(3, "Análisis");
        when(competenciaDAO.findById(3)).thenReturn(java.util.Optional.of(competencia));
        when(factorDAO.findByCompetenciaCodigoOrderByNroOrdenAsc(3))
                .thenReturn(List.of(
                        factor(21, "Uno", competencia),
                        Factor.builder()
                                .codigo(22)
                                .nombre("Tres")
                                .nroOrden(3)
                                .competencia(competencia)
                                .eliminado(true)
                                .build()));

        assertThat(gestorFactor.obtenerOrdenesDisponibles(3)).containsExactly(2, 4);
    }

    private Competencia competencia(int codigo, String nombre) {
        return Competencia.builder()
                .codigo(codigo)
                .nombre(nombre)
                .eliminado(false)
                .build();
    }

    private Factor factor(int codigo, String nombre, Competencia competencia) {
        return Factor.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion("Descripción")
                .nroOrden(1)
                .competencia(competencia)
                .eliminado(false)
                .build();
    }
}
