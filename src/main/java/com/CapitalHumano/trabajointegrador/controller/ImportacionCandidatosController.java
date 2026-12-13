package com.CapitalHumano.trabajointegrador.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.CapitalHumano.trabajointegrador.dto.EstadisticasInformeDTO;
import com.CapitalHumano.trabajointegrador.service.GestorImportacionCandidatos;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/candidatos")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class ImportacionCandidatosController {

    private final GestorImportacionCandidatos gestorImportacionCandidatos;

    // CU 06: Importar candidatos desde un CSV (multipart, campo "archivo").
    // Los errores de validación llegan como IllegalArgumentException y los
    // transforma ApiExceptionHandler en un 400 con el detalle.
    @PostMapping(path = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EstadisticasInformeDTO> importarCandidatos(
            @RequestParam("archivo") MultipartFile archivo) {
        String nombre = archivo.getOriginalFilename();
        if (nombre == null || !nombre.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("El archivo debe tener extensión .csv.");
        }
        return ResponseEntity.ok(gestorImportacionCandidatos.importarInforme(archivo));
    }
}
