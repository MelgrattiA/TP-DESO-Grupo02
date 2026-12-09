package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.CapitalHumano.trabajointegrador.dto.FactorGestionDTO;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.repository.FactorDAO;

@ExtendWith(MockitoExtension.class)
class GestorFactorTest {

    @Mock
    private FactorDAO factorDAO;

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
