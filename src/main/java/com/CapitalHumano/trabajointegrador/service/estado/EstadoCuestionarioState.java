package com.CapitalHumano.trabajointegrador.service.estado;

import com.CapitalHumano.trabajointegrador.dto.EstadoInstruccionesCuestionarioDTO;
import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

public interface EstadoCuestionarioState {

    int ID_ACTIVO = 1;
    int ID_EN_PROCESO = 2;
    int ID_COMPLETO = 3;
    int ID_INCOMPLETO = 4;
    int ID_SIN_CONTESTAR = 5;

    EstadoCuestionarioState ACTIVO = new EstadoActivo();
    EstadoCuestionarioState EN_PROCESO = new EstadoEnProceso();
    EstadoCuestionarioState COMPLETO = new EstadoCompleto();
    EstadoCuestionarioState INCOMPLETO = new EstadoIncompleto();
    EstadoCuestionarioState SIN_CONTESTAR = new EstadoSinContestar();

    int getId();

    boolean permiteIniciar();

    Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion);

    static EstadoCuestionarioState desdeId(Integer id) {
        if (id == null) {
            throw new IllegalStateException("El cuestionario no tiene un estado asignado");
        }
        return switch (id) {
            case ID_ACTIVO -> ACTIVO;
            case ID_EN_PROCESO -> EN_PROCESO;
            case ID_COMPLETO -> COMPLETO;
            case ID_INCOMPLETO -> INCOMPLETO;
            case ID_SIN_CONTESTAR -> SIN_CONTESTAR;
            default -> throw new IllegalStateException(
                    "El cuestionario posee un estado no soportado");
        };
    }

    record Decision(
            EstadoInstruccionesCuestionarioDTO respuesta,
            Integer nuevoEstadoId,
            String accion) {
    }
}
