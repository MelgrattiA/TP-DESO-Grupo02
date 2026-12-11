package com.CapitalHumano.trabajointegrador.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PreguntaDTO {
    private Integer codigoPregunta;
    private String competencia;
    private String factor;
    private String pregunta;

    public PreguntaDTO(String competencia, String factor, String pregunta) {
        this(null, competencia, factor, pregunta);
    }
}
