package com.CapitalHumano.trabajointegrador.dto;

import java.util.List;

public record PreguntaDetalleDTO(
        Integer codigo,
        Integer codigoCompetencia,
        String competencia,
        Integer codigoFactor,
        String factor,
        String nombre,
        String pregunta,
        String descripcion,
        Long idOpcionRespuesta,
        String nombreOpcionRespuesta,
        List<PonderacionItemResponseDTO> ponderaciones) {
}
