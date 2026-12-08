package com.CapitalHumano.trabajointegrador.security;

import java.io.Serializable;

/**
 * Identifica al candidato autenticado dentro de la sesión HTTP.
 *
 * Guarda únicamente el identificador del candidato y la clave de su
 * cuestionario activo. El controlador podrá obtener el cuestionario sin
 * confiar en una clave recibida desde la URL.
 */
public record CandidatoPrincipal(
        Integer idCandidato,
        String idCuestionario) implements Serializable {

    /**
     * Evita mostrar la clave del cuestionario en logs o excepciones.
     *
     * @return representación segura con únicamente el identificador del candidato
     */
    @Override
    public String toString() {
        return "CandidatoPrincipal{idCandidato=" + idCandidato + "}";
    }
}
