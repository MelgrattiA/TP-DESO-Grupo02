package com.CapitalHumano.trabajointegrador.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.CandidatoRestauracionPreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.CrearPreguntaRequest;
import com.CapitalHumano.trabajointegrador.dto.FactorCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.ItemOpcionCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaCreadaDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaDetalleDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaIAEntradaDTO;
import com.CapitalHumano.trabajointegrador.service.GestorPregunta;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/preguntas")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor 
public class PreguntaController {
    private final GestorPregunta gestorPregunta;
   //busca la pregunta por competencia, factor y/o pregunta, si no ingresa ninguno de los tres,
   //informa al usuario que debe ingresar al menos uno de los tres parametros
    @GetMapping 
    public ResponseEntity<?> buscarPreguntas(
        @RequestParam(required = false) String competencia,
        @RequestParam(required = false) String factor,
        @RequestParam(required = false) String pregunta){
            try {
                List<PreguntaDTO> preguntaLista = gestorPregunta.buscarPreguntas(competencia, factor, pregunta);
                return ResponseEntity.ok(preguntaLista);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

    // Recupera los datos activos necesarios para precargar el formulario de edición.
    @GetMapping("/{codigoPregunta}")
    public ResponseEntity<PreguntaDetalleDTO> obtenerDetallePregunta(
            @PathVariable Integer codigoPregunta) {
        return ResponseEntity.ok(
                gestorPregunta.obtenerDetallePregunta(codigoPregunta));
    }
    //crea una nueva pregunta
    @PostMapping
    public ResponseEntity<PreguntaCreadaDTO> crearPregunta(
            @Valid @RequestBody CrearPreguntaRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(gestorPregunta.crearPregunta(solicitud));
    }

    // Actualiza la pregunta indicada sin permitir cambiar su factor.
    @PutMapping("/{codigoPregunta}")
    public ResponseEntity<PreguntaCreadaDTO> modificarPregunta(
            @PathVariable Integer codigoPregunta,
            @Valid @RequestBody CrearPreguntaRequest preguntaModificada) {
        return ResponseEntity.ok(
                gestorPregunta.modificarPregunta(
                        preguntaModificada,
                        codigoPregunta));
    }


    //restaura una pregunta eliminada  
    @PostMapping("/{codigo}/restaurar")
    public ResponseEntity<CandidatoRestauracionPreguntaDTO> restaurarPregunta(
            @PathVariable Integer codigo) {
        return ResponseEntity.ok(gestorPregunta.restaurarPregunta(codigo));
    }
    //lista todas las competencias disponibles
    @GetMapping("/competencias")
    public ResponseEntity<List<CompetenciaCatalogoDTO>> listarCompetencias() {
        return ResponseEntity.ok(gestorPregunta.listarCompetenciasDisponibles());
    }
    //lista todos los factores disponibles para una competencia específica
    @GetMapping("/competencias/{codigoCompetencia}/factores")
    public ResponseEntity<List<FactorCatalogoDTO>> listarFactores(
            @PathVariable Integer codigoCompetencia) {
        return ResponseEntity.ok(
                gestorPregunta.listarFactoresDisponibles(codigoCompetencia));
    }
    //lista todas las opciones de respuesta disponibles
    @GetMapping("/opciones-respuesta")
    public ResponseEntity<List<OpcionRespuestaCatalogoDTO>> listarOpcionesRespuesta() {
        return ResponseEntity.ok(
                gestorPregunta.listarOpcionesRespuestaDisponibles());
    }
    //lista todos los items disponibles para una opción de respuesta específica
    @GetMapping("/opciones-respuesta/{idOpcionRespuesta}/items")
    public ResponseEntity<List<ItemOpcionCatalogoDTO>> listarItemsOpcionRespuesta(
            @PathVariable Long idOpcionRespuesta) {
        return ResponseEntity.ok(
                gestorPregunta.listarItemsDisponibles(idOpcionRespuesta));
    }

    //Devuelve la todos los campos generados por la ia y los cargados para su creación
    @PostMapping("/generar-ia")
    public ResponseEntity<?> generarPreguntaIA(@RequestBody(required = false) PreguntaIAEntradaDTO dto){
        try {
            CrearPreguntaRequest resultado = gestorPregunta.generarPreguntaIA(dto);
            return ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    //Elimina una pregunta de manera lógica.
    @PostMapping("/eliminar")
    public ResponseEntity<String> eliminarPreguntaLogicamente(@RequestBody(required = true) PreguntaDTO preguntaAEliminar  , Authentication autor)
    {
        return ResponseEntity.ok(gestorPregunta.eliminarPreguntaLogicamente(preguntaAEliminar, autor));
    }
}
