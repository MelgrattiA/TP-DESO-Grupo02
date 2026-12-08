package com.CapitalHumano.trabajointegrador.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.entity.Candidato;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;
import com.CapitalHumano.trabajointegrador.repository.CandidatoDAO;
import com.CapitalHumano.trabajointegrador.repository.CuestionarioDAO;
import com.CapitalHumano.trabajointegrador.security.CandidatoPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * Valida las credenciales de acceso de un candidato.
 *
 * La validación combina los datos personales con el estado del cuestionario:
 * si falta cualquiera de ellos o la clave no coincide, devuelve vacío para
 * que el controlador responda siempre el mismo error genérico.
 */
@Service
@RequiredArgsConstructor
public class CandidatoAuthService {

    private final CandidatoDAO candidatoDAO;
    private final CuestionarioDAO cuestionarioDAO;

    /**
     * Busca el candidato y su cuestionario activo o en proceso.
     *
     * @param tipoDocumento tipo de documento informado por el candidato
     * @param nroDocumento número de documento informado por el candidato
     * @param clave clave del cuestionario
     * @return principal candidato válido, o vacío si cualquier dato no coincide
     */
    public Optional<CandidatoPrincipal> autenticar(
            String tipoDocumento,
            Integer nroDocumento,
            String clave) {
        if (tipoDocumento == null
                || tipoDocumento.isBlank()
                || nroDocumento == null
                || nroDocumento <= 0
                || clave == null
                || clave.isBlank()) {
            return Optional.empty();
        }

        String tipoNormalizado = tipoDocumento.trim()
                .toUpperCase(Locale.ROOT);
        String claveNormalizada = clave.trim();

        Candidato candidato = candidatoDAO
                .findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                        tipoNormalizado,
                        nroDocumento);
        if (candidato == null) {
            return Optional.empty();
        }

        Optional<Cuestionario> cuestionario =
                cuestionarioDAO.buscarActivoOEnProceso(
                        candidato.getNroCandidato());
        if (cuestionario.isEmpty()
                || !claveNormalizada.equals(cuestionario.get().getClave())) {
            return Optional.empty();
        }

        Cuestionario cuestionarioValido = cuestionario.get();
        return Optional.of(new CandidatoPrincipal(
                candidato.getNroCandidato(),
                cuestionarioValido.getClave()));
    }
}
