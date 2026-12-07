package com.CapitalHumano.trabajointegrador.service.estado;

import java.time.LocalDateTime;

import com.CapitalHumano.trabajointegrador.dto.EstadoInstruccionesCuestionarioDTO;
import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

// Enum que representa los diferentes estados de un cuestionario y sus comportamientos asociados
public enum EstadoCuestionarioState {
    ACTIVO(1) {
        @Override
        public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
            return evaluarEnCurso(
                    cuestionario,
                    configuracion,
                    cuestionario.getFechaCreacion(),
                    configuracion.getTiempoMaximoActivoDias(),
                    SIN_CONTESTAR,
                    ESTADO_TIEMPO_INICIO,
                    MENSAJE_TIEMPO_INICIO);
        }

        @Override
        public boolean permiteIniciar() {
            return true;
        }
    },
    EN_PROCESO(2) {
        @Override
        public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
            return evaluarEnCurso(
                    cuestionario,
                    configuracion,
                    cuestionario.getFechaInicio(),
                    configuracion.getTiempoMaximoCompletarDias(),
                    INCOMPLETO,
                    ESTADO_TIEMPO_COMPLETAR,
                    MENSAJE_TIEMPO_COMPLETAR);
        }

        @Override
        public boolean permiteIniciar() {
            return true;
        }
    },
    COMPLETO(3) {
        @Override
        public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
            return decision(ESTADO_COMPLETO, MENSAJE_COMPLETO, false, configuracion);
        }
    },
    INCOMPLETO(4) {
        @Override
        public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
            boolean excedioAccesos = cuestionario.getCantidadAccesos() != null
                    && cuestionario.getCantidadAccesos() >= configuracion.getMaximoAccesos();
            return excedioAccesos
                    ? decision(
                            ESTADO_MAX_ACCESOS,
                            MENSAJE_MAX_ACCESOS,
                            false,
                            configuracion)
                    : decision(
                            ESTADO_TIEMPO_COMPLETAR,
                            MENSAJE_TIEMPO_COMPLETAR,
                            false,
                            configuracion);
        }
    },
    SIN_CONTESTAR(5) {
        @Override
        public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
            return decision(
                    ESTADO_TIEMPO_INICIO,
                    MENSAJE_TIEMPO_INICIO,
                    false,
                    configuracion);
        }
    };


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

    EstadoCuestionarioState(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public boolean permiteIniciar() {
        return false;
    }

    // Metodo abstracto que debe ser implementado por cada estado para evaluar el cuestionario
    // Devuelve una Decision que contiene la respuesta a mostrar, el nuevo estado (si aplica) y la accion tomada
    public abstract Decision evaluar(
            Cuestionario cuestionario,
            ConfiguracionSistema configuracion);

    // Metodo para obtener el estado del cuestionario a partir de su ID
    public static EstadoCuestionarioState desdeId(Integer id) {
        if (id == null) {
            throw new IllegalStateException("El cuestionario no tiene un estado asignado");
        }
        for (EstadoCuestionarioState estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new IllegalStateException("El cuestionario posee un estado no soportado");
    }

    // Metodo auxiliar para evaluar un cuestionario en curso (ACTIVO o EN_PROCESO)
    private static Decision evaluarEnCurso(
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
                    INCOMPLETO.id,
                    "Cuestionario incompleto por superar accesos máximos");
        }

        if (fechaLimiteBase != null
                && LocalDateTime.now().isAfter(fechaLimiteBase.plusDays(diasLimite))) {
            String accion = "Cuestionario vencido por superar el tiempo máximo";
            return new Decision(
                    decision(
                            estadoPantallaVencido,
                            mensajeVencido,
                            false,
                            configuracion).respuesta(),
                    estadoVencido.id,
                    accion);
        }

        return decision(ESTADO_NORMAL, "", true, configuracion);
    }

    // Metodo auxiliar para crear una decisión con los parámetros proporcionados
    private static Decision decision(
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

    // Clase interna que representa la decisión tomada al evaluar un cuestionario
    public record Decision(
            EstadoInstruccionesCuestionarioDTO respuesta,
            Integer nuevoEstadoId,
            String accion) {
    }
}
