package com.CapitalHumano.trabajointegrador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CrearCompetenciaRequest(
        @NotNull(message = "El código es obligatorio") @Positive(message = "El código debe ser mayor a cero") Integer codigo,

        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre no puede superar los 100 caracteres") String nombre,

        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres") String descripcion) {

    public CrearCompetenciaRequest {
        nombre = (nombre == null) ? null : nombre.trim();
        descripcion = (descripcion == null || descripcion.isBlank())
                ? null
                : descripcion.trim();
    }
}