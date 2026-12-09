package com.CapitalHumano.trabajointegrador.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.ResponderBloqueDTO;
import com.CapitalHumano.trabajointegrador.security.CandidatoPrincipal;
import com.CapitalHumano.trabajointegrador.service.GestorCuestionario;

import lombok.RequiredArgsConstructor;

/**
 * Expone las operaciones del cuestionario autenticado sin aceptar su clave
 * desde la URL, para que un candidato no pueda cambiarla por la de otra persona.
 */
@RestController
@RequestMapping("/api/cuestionarios")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class CuestionarioController {
    private static final String MENSAJE_SESION_REQUERIDA =
            "Debe iniciar sesión como candidato";

    private final GestorCuestionario gestorCuestionario;

    /**
     * Obtiene el bloque pendiente del cuestionario asociado a la sesión actual.
     *
     * @param candidato principal autenticado del candidato
     * @return bloque pendiente o un ProblemDetail 401 si no hay sesión de
     *         candidato
     */
    @GetMapping("/actual/bloque-pendiente")
    public ResponseEntity<?> obtenerBloquePendiente(
            @AuthenticationPrincipal CandidatoPrincipal candidato) {
        if (!esCandidatoValido(candidato)) {
            return respuestaSinSesionCandidato();
        }
        return ResponseEntity.ok(
                gestorCuestionario.obtenerBloquePendiente(candidato.idCuestionario()));
    }

    /**
     * Inicia el cuestionario que pertenece al candidato autenticado.
     *
     * @param candidato principal autenticado del candidato
     * @return primer bloque o un ProblemDetail 401 si no hay sesión de candidato
     */
    @PostMapping("/actual/iniciar")
    public ResponseEntity<?> iniciarCuestionario(
            @AuthenticationPrincipal CandidatoPrincipal candidato) {
        if (!esCandidatoValido(candidato)) {
            return respuestaSinSesionCandidato();
        }
        return ResponseEntity.ok(
                gestorCuestionario.iniciarCuestionario(candidato.idCuestionario()));
    }

    /**
     * Consulta las instrucciones del cuestionario de la sesión actual.
     *
     * @param candidato principal autenticado del candidato
     * @return instrucciones o un ProblemDetail 401 si no hay sesión de
     *         candidato
     */
    @GetMapping("/actual/instrucciones")
    public ResponseEntity<?> obtenerEstadoInstrucciones(
            @AuthenticationPrincipal CandidatoPrincipal candidato) {
        if (!esCandidatoValido(candidato)) {
            return respuestaSinSesionCandidato();
        }
        return ResponseEntity.ok(
                gestorCuestionario.obtenerEstadoInstrucciones(candidato.idCuestionario()));
    }

    /**
     * Guarda las respuestas del bloque del cuestionario asociado a la sesión.
     *
     * @param idBloque identificador del bloque que se está respondiendo
     * @param solicitud respuestas elegidas para el bloque
     * @param candidato principal autenticado del candidato
     * @return resultado del guardado o un ProblemDetail 401 si no hay sesión de
     *         candidato
     */
    @PostMapping("/actual/bloques/{idBloque}/respuestas")
    public ResponseEntity<?> responderBloque(
            @PathVariable Long idBloque,
            @RequestBody ResponderBloqueDTO solicitud,
            @AuthenticationPrincipal CandidatoPrincipal candidato) {
        if (!esCandidatoValido(candidato)) {
            return respuestaSinSesionCandidato();
        }
        return ResponseEntity.ok(gestorCuestionario.responderBloque(
                candidato.idCuestionario(),
                idBloque,
                solicitud == null ? null : solicitud.getRespuestas()));
    }

    private boolean esCandidatoValido(CandidatoPrincipal candidato) {
        return candidato != null
                && candidato.idCandidato() != null
                && candidato.idCuestionario() != null
                && !candidato.idCuestionario().isBlank();
    }

    private ResponseEntity<ProblemDetail> respuestaSinSesionCandidato() {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                MENSAJE_SESION_REQUERIDA);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problema);
    }
}
