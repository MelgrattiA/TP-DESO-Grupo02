package com.CapitalHumano.trabajointegrador.service.estado;

import com.CapitalHumano.trabajointegrador.entity.ConfiguracionSistema;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

public final class EstadoCompleto extends EstadoCuestionarioBase {

    EstadoCompleto() {
        super(ID_COMPLETO);
    }

    @Override
    public Decision evaluar(Cuestionario cuestionario, ConfiguracionSistema configuracion) {
        return decisionCompleto(configuracion);
    }
}
