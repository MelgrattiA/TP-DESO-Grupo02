package com.CapitalHumano.trabajointegrador.adapter;

import com.CapitalHumano.trabajointegrador.dto.CrearPreguntaRequest;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;

public interface AsistenteIA {
    CrearPreguntaRequest generarPreguntaIA(Competencia competencia, Factor factor, String descripcion, OpcionRespuesta opcionRespuesta);
}
