package com.CapitalHumano.trabajointegrador.service.estado;

import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

public final class EstadoActivo extends EstadoCuestionarioBase {

    EstadoActivo() {
        super(ID_ACTIVO);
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
                cuestionario.getFechaCreacion(),
                configuracion.getTiempoMaximoActivoDias(),
                SIN_CONTESTAR,
                "tiempo-inicio",
                "Se supero el tiempo limite para iniciar el cuestionario.");
    }
}
