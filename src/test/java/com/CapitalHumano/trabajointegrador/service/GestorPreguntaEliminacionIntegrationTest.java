package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;

import com.CapitalHumano.trabajointegrador.config.PostgreSqlTestConfiguration;
import com.CapitalHumano.trabajointegrador.dto.PreguntaDTO;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.entity.Pregunta;
import com.CapitalHumano.trabajointegrador.entity.RegistroEliminacion;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.FactorDAO;
import com.CapitalHumano.trabajointegrador.repository.OpcionRespuestaDAO;
import com.CapitalHumano.trabajointegrador.repository.PreguntaDAO;
import com.CapitalHumano.trabajointegrador.repository.RegistroEliminacionDAO;

@SpringBootTest
@ActiveProfiles("test")
@Import(PostgreSqlTestConfiguration.class)
class GestorPreguntaEliminacionIntegrationTest {

    private static final AtomicInteger CODIGO_TEST = new AtomicInteger(990000);
    private static final String USUARIO = "CONSULTOR CU023";

    @Autowired
    private GestorPregunta gestorPregunta;

    @Autowired
    private CompetenciaDAO competenciaDAO;

    @Autowired
    private FactorDAO factorDAO;

    @Autowired
    private OpcionRespuestaDAO opcionRespuestaDAO;

    @Autowired
    private PreguntaDAO preguntaDAO;

    @Autowired
    private RegistroEliminacionDAO registroEliminacionDAO;

    @Test
    void bajaPreguntaYRegistraAuditoriaCompleta() {
        Contexto contexto = crearContexto();
        Pregunta pregunta = crearPregunta(contexto, "PREGUNTA " + contexto.codigo());
        LocalDateTime inicio = LocalDateTime.now().minusSeconds(1);
        long auditoriasAntes = registroEliminacionDAO.count();

        String respuesta = gestorPregunta.eliminarPreguntaLogicamente(
                solicitud(contexto, pregunta.getNombre()),
                autenticacion());

        LocalDateTime fin = LocalDateTime.now().plusSeconds(1);
        assertThat(respuesta).isEqualTo(pregunta.getNombre());
        assertThat(preguntaDAO.findById(pregunta.getCodigo())
                .orElseThrow()
                .getEliminado()).isTrue();
        assertThat(registroEliminacionDAO.count()).isEqualTo(auditoriasAntes + 1);

        RegistroEliminacion auditoria = registroEliminacionDAO.findAll().stream()
                .filter(registro -> USUARIO.equals(registro.getNombreUsuario()))
                .findFirst()
                .orElseThrow();
        LocalDateTime fechaHoraAuditoria = auditoria.getFecha()
                .atTime(auditoria.getHora());

        assertThat(auditoria.getNombreEntidadEliminada())
                .isEqualTo(pregunta.getNombre());
        assertThat(auditoria.getTipoEntidadEliminada()).isEqualTo("Pregunta");
        assertThat(fechaHoraAuditoria).isBetween(inicio, fin);
    }

    @Test
    void solicitudInvalidaNoModificaPreguntaNiCreaAuditoria() {
        Contexto contexto = crearContexto();
        Pregunta pregunta = crearPregunta(contexto, "PREGUNTA " + contexto.codigo());
        long auditoriasAntes = registroEliminacionDAO.count();

        assertThatThrownBy(() -> gestorPregunta.eliminarPreguntaLogicamente(
                new PreguntaDTO(contexto.nombreCompetencia(), " ", pregunta.getNombre()),
                autenticacion()))
                .isInstanceOf(IllegalArgumentException.class);

        assertQuePermaneceActiva(pregunta);
        assertThat(registroEliminacionDAO.count()).isEqualTo(auditoriasAntes);
    }

    @Test
    void preguntaSinCoincidenciasNoModificaPreguntasNiCreaAuditoria() {
        Contexto contexto = crearContexto();
        Pregunta pregunta = crearPregunta(contexto, "PREGUNTA EXISTENTE");
        long auditoriasAntes = registroEliminacionDAO.count();

        assertThatThrownBy(() -> gestorPregunta.eliminarPreguntaLogicamente(
                solicitud(contexto, "PREGUNTA INEXISTENTE"),
                autenticacion()))
                .isInstanceOf(IllegalArgumentException.class);

        assertQuePermaneceActiva(pregunta);
        assertThat(registroEliminacionDAO.count()).isEqualTo(auditoriasAntes);
    }

    @Test
    void coincidenciaAmbiguaNoModificaPreguntasNiCreaAuditoria() {
        Contexto contexto = crearContexto();
        Pregunta primera = crearPregunta(contexto, "PRIMERA " + contexto.codigo());
        Pregunta segunda = crearPregunta(contexto, "SEGUNDA " + contexto.codigo());
        long auditoriasAntes = registroEliminacionDAO.count();

        assertThatThrownBy(() -> gestorPregunta.eliminarPreguntaLogicamente(
                solicitud(contexto, "%"),
                autenticacion()))
                .isInstanceOf(IllegalArgumentException.class);

        assertQuePermaneceActiva(primera);
        assertQuePermaneceActiva(segunda);
        assertThat(registroEliminacionDAO.count()).isEqualTo(auditoriasAntes);
    }

    private Contexto crearContexto() {
        int codigo = CODIGO_TEST.getAndAdd(10);
        Competencia competencia = competenciaDAO.saveAndFlush(
                Competencia.builder()
                        .codigo(codigo)
                        .nombre("COMPETENCIA CU023 " + codigo)
                        .descripcion("PRUEBA CU023")
                        .eliminado(false)
                        .build());
        Factor factor = factorDAO.saveAndFlush(
                Factor.builder()
                        .codigo(codigo + 1)
                        .nombre("FACTOR CU023 " + codigo)
                        .descripcion("PRUEBA CU023")
                        .nroOrden(1)
                        .competencia(competencia)
                        .eliminado(false)
                        .build());
        OpcionRespuesta opcion = opcionRespuestaDAO.saveAndFlush(
                OpcionRespuesta.builder()
                        .nombre("OPCIÓN CU023 " + codigo)
                        .descripcion("PRUEBA CU023")
                        .eliminado(false)
                        .build());
        return new Contexto(
                codigo,
                competencia.getNombre(),
                factor.getNombre(),
                factor,
                opcion);
    }

    private Pregunta crearPregunta(Contexto contexto, String nombre) {
        return preguntaDAO.saveAndFlush(Pregunta.builder()
                .nombre(nombre)
                .pregunta("TEXTO " + nombre)
                .factor(contexto.factor())
                .opcionRespuesta(contexto.opcion())
                .eliminado(false)
                .build());
    }

    private PreguntaDTO solicitud(Contexto contexto, String nombrePregunta) {
        return new PreguntaDTO(
                contexto.nombreCompetencia(),
                contexto.nombreFactor(),
                nombrePregunta);
    }

    private TestingAuthenticationToken autenticacion() {
        return new TestingAuthenticationToken(USUARIO, null);
    }

    private void assertQuePermaneceActiva(Pregunta pregunta) {
        assertThat(preguntaDAO.findById(pregunta.getCodigo())
                .orElseThrow()
                .getEliminado()).isFalse();
    }

    private record Contexto(
            int codigo,
            String nombreCompetencia,
            String nombreFactor,
            Factor factor,
            OpcionRespuesta opcion) {
    }
}
