package com.CapitalHumano.trabajointegrador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

@Getter 
@Builder
@AllArgsConstructor 
@EqualsAndHashCode 
public class PuestoDTO {
    @NonNull 
    private String nombre;
    @NonNull 
    private String empresa;
    @NonNull 
    private String codigo;
}
