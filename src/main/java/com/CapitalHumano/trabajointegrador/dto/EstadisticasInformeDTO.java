package com.CapitalHumano.trabajointegrador.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Resultado de importar un archivo CSV de candidatos (CU 006).
 *
 * Cada fila del archivo se cuenta en una única categoría: las filas marcadas
 * como eliminadas se cuentan en {@code candidatosEliminados}; el resto, como
 * creadas o actualizadas según existiera o no el número de candidato.
 */
@Getter
@AllArgsConstructor
public class EstadisticasInformeDTO {
    private int candidatosCreados;
    private int candidatosActualizados;
    private int candidatosEliminados;
}
