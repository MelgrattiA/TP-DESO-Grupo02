package com.CapitalHumano.trabajointegrador.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.CompetenciaDetallesDTO;
import com.CapitalHumano.trabajointegrador.service.GestorCompetencia;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/competencias")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class CompetenciaController {

    private final GestorCompetencia gestorCompetencia;

    @GetMapping
    public ResponseEntity<List<CompetenciaDetallesDTO>> buscarCompetencias(
            @RequestParam(required = false) Integer codigo,
            @RequestParam(required = false) String nombre) {
        List<CompetenciaDetallesDTO> competencias = gestorCompetencia.buscarCompetencias(codigo, nombre);
        return ResponseEntity.ok(competencias);
    }
}