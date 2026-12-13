package com.CapitalHumano.trabajointegrador.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.CapitalHumano.trabajointegrador.config.PostgreSqlTestConfiguration;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;

@SpringBootTest
@ActiveProfiles("test")
@Import(PostgreSqlTestConfiguration.class)
class FactorDAOIntegrationTest {

    @Autowired
    private FactorDAO factorDAO;

    @Autowired
    private CompetenciaDAO competenciaDAO;

    @Test
    @Transactional
    void buscaPorCoincidenciaParcialYOrdenaPorNombreExcluyendoEliminados() {
        Competencia competencia = competenciaDAO.saveAndFlush(
                Competencia.builder()
                        .codigo(982001)
                        .nombre("Competencia de prueba factor")
                        .eliminado(false)
                        .build());
        factorDAO.saveAllAndFlush(List.of(
                factor(982001, "Zeta de prueba", 1, competencia, false),
                factor(982002, "Alfa de prueba", 2, competencia, false),
                factor(982003, "Beta de prueba", 3, competencia, true)));

        assertThat(factorDAO.existeActivoPorNombreNormalizado("ZETA DE PRUEBA"))
                .isTrue();
        assertThat(factorDAO.existeActivoPorNombreNormalizado("BETA DE PRUEBA"))
                .isFalse();
        assertThat(factorDAO.existsByCompetenciaCodigoAndNroOrden(
                competencia.getCodigo(), 3))
                .isTrue();
        assertThat(factorDAO.findByCompetenciaCodigoOrderByNroOrdenAsc(
                        competencia.getCodigo()))
                .hasSize(3);

        List<Factor> encontrados =
                factorDAO.buscarFactores("%prueba%", "%de%");

        assertThat(encontrados)
                .extracting(Factor::getNombre)
                .containsExactly("Alfa de prueba", "Zeta de prueba");
    }

    private Factor factor(
            int codigo,
            String nombre,
            int orden,
            Competencia competencia,
            boolean eliminado) {
        return Factor.builder()
                .codigo(codigo)
                .nombre(nombre)
                .nroOrden(orden)
                .competencia(competencia)
                .eliminado(eliminado)
                .build();
    }
}
