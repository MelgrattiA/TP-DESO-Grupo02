package com.CapitalHumano.trabajointegrador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    @Size(max = 255, message = "La descripción de la opción no puede superar los 255 caracteres")
    private String descripcion;
}
