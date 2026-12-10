package com.CapitalHumano.trabajointegrador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

@Getter
@AllArgsConstructor
@Builder 
@EqualsAndHashCode 
public class CompetenciaDTO {
    @NonNull 
    private Integer codigo;
    @NonNull 
    private String nombre;
}