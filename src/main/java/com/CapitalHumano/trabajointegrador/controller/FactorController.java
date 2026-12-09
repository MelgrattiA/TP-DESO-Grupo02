package com.CapitalHumano.trabajointegrador.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.FactorGestionDTO;
import com.CapitalHumano.trabajointegrador.service.GestorFactor;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/factores")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class FactorController {

    private final GestorFactor gestorFactor;

    @GetMapping
    public ResponseEntity<List<FactorGestionDTO>> buscarFactores(
            @RequestParam(required = false) String competencia,
            @RequestParam(required = false) String factor) {
        return ResponseEntity.ok(gestorFactor.buscarFactores(competencia, factor));
    }
}
