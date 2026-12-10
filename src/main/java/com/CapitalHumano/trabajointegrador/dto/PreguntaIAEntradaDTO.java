package com.CapitalHumano.trabajointegrador.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PreguntaIAEntradaDTO {
    Integer codigoCompetencia;
    Integer codigoFactor;
    String descripcion;
    Long idOpcionRespuesta;
}
