package com.CapitalHumano.trabajointegrador.service.estado;

import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

public final class EstadoEnProceso extends EstadoCuestionarioBase {

    EstadoEnProceso() {
        super(ID_EN_PROCESO);
    }

    @Override
    public boolean permiteIniciar() {
        return true;
    }

    @Override
    public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
        return evaluarEnCurso(
                cuestionario,
                configuracion,
                cuestionario.getFechaInicio(),
                configuracion.getTiempoMaximoCompletarDias(),
                INCOMPLETO,
                "tiempo-completar",
                "Se supero el tiempo limite para terminar de completar el cuestionario.");
    }
}
