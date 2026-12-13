package com.CapitalHumano.trabajointegrador.dto;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CrearFactorRequest(
        @NotNull @Positive Integer codigo,
        @NotBlank @Size(max = 255) String nombre,
        @NotBlank @Size(max = 255) String descripcion,
        @NotNull @Positive Integer codigoCompetencia,
        @NotNull @Positive Integer nroOrden) {

    public CrearFactorRequest {
        nombre = normalizarLiteral(nombre);
        descripcion = normalizarLiteral(descripcion);
    }

    private static String normalizarLiteral(String valor) {
        return valor == null ? null : valor.trim().toUpperCase(Locale.ROOT);
    }
}
