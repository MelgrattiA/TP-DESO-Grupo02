package com.CapitalHumano.trabajointegrador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemOpcionRespuestaRequestDTO {

    @NotNull(message = "El orden de visualización es obligatorio")
    private Integer ordenVisualizacion;

    @NotBlank(message = "La descripción de la opción es obligatoria")
    private String descripcion;
}