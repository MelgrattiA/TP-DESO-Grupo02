package com.CapitalHumano.trabajointegrador.service.estado;

import java.time.LocalDateTime;

import com.CapitalHumano.trabajointegrador.dto.EstadoInstruccionesCuestionarioDTO;
import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

abstract class EstadoCuestionarioBase implements EstadoCuestionarioState {

    private static final String ESTADO_NORMAL = "normal";
    private static final String ESTADO_MAX_ACCESOS = "max-accesos";
    private static final String ESTADO_TIEMPO_COMPLETAR = "tiempo-completar";
    private static final String ESTADO_TIEMPO_INICIO = "tiempo-inicio";
    private static final String ESTADO_COMPLETO = "completo";

    private static final String MENSAJE_MAX_ACCESOS =
            "Superaste la cantidad maxima de accesos permitidos al cuestionario.";
    private static final String MENSAJE_TIEMPO_COMPLETAR =
            "Se supero el tiempo limite para terminar de completar el cuestionario.";
    private static final String MENSAJE_TIEMPO_INICIO =
            "Se supero el tiempo limite para iniciar el cuestionario.";
    private static final String MENSAJE_COMPLETO = "Este cuestionario ya fue completado.";

    private final int id;

    EstadoCuestionarioBase(int id) {
        this.id = id;
    }

    @Override
    public final int getId() {
        return id;
    }

    @Override
    public boolean permiteIniciar() {
        return false;
    }

    protected final Decision evaluarEnCurso(
            Cuestionario cuestionario,
            ConfiguracionSistema configuracion,
            LocalDateTime fechaLimiteBase,
            int diasLimite,
            EstadoCuestionarioState estadoVencido,
            String estadoPantallaVencido,
            String mensajeVencido) {
        if (!cuestionario.verificarAcceso(configuracion.getMaximoAccesos())) {
            return new Decision(
                    decision(
                            ESTADO_MAX_ACCESOS,
                            MENSAJE_MAX_ACCESOS,
                            false,
                            configuracion).respuesta(),
                    ID_INCOMPLETO,
                    "Cuestionario incompleto por superar accesos máximos");
        }

        if (fechaLimiteBase != null
                && LocalDateTime.now().isAfter(fechaLimiteBase.plusDays(diasLimite))) {
            return new Decision(
                    decision(
                            estadoPantallaVencido,
                            mensajeVencido,
                            false,
                            configuracion).respuesta(),
                    estadoVencido.getId(),
                    "Cuestionario vencido por superar el tiempo máximo");
        }

        return decision(ESTADO_NORMAL, "", true, configuracion);
    }

    protected final Decision decisionCompleto(ConfiguracionSistema configuracion) {
        return decision(ESTADO_COMPLETO, MENSAJE_COMPLETO, false, configuracion);
    }

    protected final Decision decisionIncompleto(
            Cuestionario cuestionario,
            ConfiguracionSistema configuracion) {
        boolean excedioAccesos = cuestionario.getCantidadAccesos() != null
                && cuestionario.getCantidadAccesos() >= configuracion.getMaximoAccesos();
        return decision(
                excedioAccesos ? ESTADO_MAX_ACCESOS : ESTADO_TIEMPO_COMPLETAR,
                excedioAccesos ? MENSAJE_MAX_ACCESOS : MENSAJE_TIEMPO_COMPLETAR,
                false,
                configuracion);
    }

    protected final Decision decisionSinContestar(ConfiguracionSistema configuracion) {
        return decision(
                ESTADO_TIEMPO_INICIO,
                MENSAJE_TIEMPO_INICIO,
                false,
                configuracion);
    }

    private Decision decision(
            String estadoPantalla,
            String mensaje,
            boolean puedeContinuar,
            ConfiguracionSistema configuracion) {
        return new Decision(
                new EstadoInstruccionesCuestionarioDTO(
                        estadoPantalla,
                        mensaje,
                        puedeContinuar,
                        configuracion.getInstruccionesCuestionario(),
                        configuracion.getCantidadPreguntasPorBloque(),
                        configuracion.getCantidadPreguntasPorFactor(),
                        configuracion.getMaximoAccesos(),
                        configuracion.getTiempoMaximoCompletarDias(),
                        configuracion.getTiempoMaximoActivoDias()),
                null,
                null);
    }
}
