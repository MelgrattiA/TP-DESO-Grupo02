package com.CapitalHumano.trabajointegrador.service.estado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

class EstadoCuestionarioStateTest {

    private final ConfiguracionSistema configuracion = ConfiguracionSistema.builder()
            .instruccionesCuestionario("Instrucciones")
            .cantidadPreguntasPorBloque(2)
            .cantidadPreguntasPorFactor(2)
            .maximoAccesos(3)
            .tiempoMaximoActivoDias(7)
            .tiempoMaximoCompletarDias(1)
            .build();

    @Test
    void activoPermiteIniciarMientrasNoExcedaLosLimites() {
        Cuestionario cuestionario = Cuestionario.builder()
                .fechaCreacion(LocalDateTime.now())
                .cantidadAccesos(0)
                .build();

        EstadoCuestionarioState.Decision decision =
                EstadoCuestionarioState.ACTIVO.evaluar(cuestionario, configuracion);

        assertThat(EstadoCuestionarioState.ACTIVO.permiteIniciar()).isTrue();
        assertThat(decision.respuesta().getEstadoPantalla()).isEqualTo("normal");
        assertThat(decision.respuesta().isPuedeContinuar()).isTrue();
        assertThat(decision.nuevoEstadoId()).isNull();
    }

    @Test
    void activoVencidoTransicionaASinContestar() {
        Cuestionario cuestionario = Cuestionario.builder()
                .fechaCreacion(LocalDateTime.now().minusDays(8))
                .cantidadAccesos(0)
                .build();

        EstadoCuestionarioState.Decision decision =
                EstadoCuestionarioState.ACTIVO.evaluar(cuestionario, configuracion);

        assertThat(decision.respuesta().getEstadoPantalla()).isEqualTo("tiempo-inicio");
        assertThat(decision.respuesta().isPuedeContinuar()).isFalse();
        assertThat(decision.nuevoEstadoId())
                .isEqualTo(EstadoCuestionarioState.SIN_CONTESTAR.getId());
    }

    @Test
    void enProcesoVencidoTransicionaAIncompleto() {
        Cuestionario cuestionario = Cuestionario.builder()
                .fechaInicio(LocalDateTime.now().minusDays(2))
                .cantidadAccesos(1)
                .build();

        EstadoCuestionarioState.Decision decision =
                EstadoCuestionarioState.EN_PROCESO.evaluar(cuestionario, configuracion);

        assertThat(decision.respuesta().getEstadoPantalla()).isEqualTo("tiempo-completar");
        assertThat(decision.nuevoEstadoId())
                .isEqualTo(EstadoCuestionarioState.INCOMPLETO.getId());
    }

    @Test
    void estadoIncompletoDistingueMaximoDeAccesosDeVencimiento() {
        Cuestionario cuestionario = Cuestionario.builder()
                .cantidadAccesos(3)
                .build();

        EstadoCuestionarioState.Decision decision =
                EstadoCuestionarioState.INCOMPLETO.evaluar(cuestionario, configuracion);

        assertThat(decision.respuesta().getEstadoPantalla()).isEqualTo("max-accesos");
        assertThat(decision.respuesta().isPuedeContinuar()).isFalse();
    }

    @Test
    void estadoNoSoportadoProduceErrorExplicito() {
        assertThatThrownBy(() -> EstadoCuestionarioState.desdeId(99))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("El cuestionario posee un estado no soportado");
    }

    @Test
    void desdeIdDevuelveUnaImplementacionConcretaDelEstado() {
        assertThat(EstadoCuestionarioState.desdeId(EstadoCuestionarioState.ID_ACTIVO))
                .isInstanceOf(EstadoActivo.class);
    }
}
