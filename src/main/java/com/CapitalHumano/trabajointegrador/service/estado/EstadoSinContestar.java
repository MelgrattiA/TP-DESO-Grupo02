package com.CapitalHumano.trabajointegrador.service.estado;

import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

public final class EstadoSinContestar extends EstadoCuestionarioBase {

    EstadoSinContestar() {
        super(ID_SIN_CONTESTAR);
    }

    @Override
    public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
        return decisionSinContestar(configuracion);
    }
}
