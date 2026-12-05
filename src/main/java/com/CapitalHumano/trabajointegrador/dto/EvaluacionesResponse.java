package com.CapitalHumano.trabajointegrador.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class EvaluacionesResponse {
    private Long numeroEvaluacion;

    public EvaluacionesResponse(Long numeroEvaluacion) {
        this.numeroEvaluacion = numeroEvaluacion;
    }
}

