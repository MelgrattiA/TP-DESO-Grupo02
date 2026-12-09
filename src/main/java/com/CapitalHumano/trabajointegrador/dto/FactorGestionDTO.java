package com.CapitalHumano.trabajointegrador.dto;

public record FactorGestionDTO(
        Integer codigo,
        String nombre,
        String descripcion,
        Integer nroOrden,
        Integer codigoCompetencia,
        String competencia) {
}
