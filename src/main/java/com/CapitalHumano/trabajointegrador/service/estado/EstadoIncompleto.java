package com.CapitalHumano.trabajointegrador.service.estado;

import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

public final class EstadoIncompleto extends EstadoCuestionarioBase {

    EstadoIncompleto() {
        super(ID_INCOMPLETO);
    }

    @Override
    public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
        return decisionIncompleto(cuestionario, configuracion);
    }
}
