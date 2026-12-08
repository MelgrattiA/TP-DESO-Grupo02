package com.CapitalHumano.trabajointegrador.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.service.GestorPuesto;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/preguntas")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class PuestoController {
    private final GestorPuesto gestorPuesto;

    @GetMapping 
    public ResponseEntity<?> buscarPuestos(
        @RequestParam(required = false) String codigo,
        @RequestParam(required = false) String nombre,
        @RequestParam(required = false) String empresa
    ){
        try {
            List<PuestoDTO> puestoDTOs = gestorPuesto.buscarPuestos(codigo, nombre, empresa);
            return ResponseEntity.ok(puestoDTOs);
        } catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
}
