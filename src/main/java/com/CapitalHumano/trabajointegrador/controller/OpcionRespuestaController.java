package com.CapitalHumano.trabajointegrador.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaBusquedaDTO;
import com.CapitalHumano.trabajointegrador.service.GestorOpcionRespuesta;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/OpcionRespuesta")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor 
public class OpcionRespuestaController 
{
    private final GestorOpcionRespuesta gestorOpcionRespuesta;   


    @GetMapping
    public ResponseEntity<List<OpcionRespuestaBusquedaDTO>> 
    buscarOpcionRespuesta(@RequestParam(required = false) String nombreOpcionRespuesta)
    {
        List<OpcionRespuestaBusquedaDTO> opcionRespuestaLista = gestorOpcionRespuesta.buscarOpcionRespuesta(nombreOpcionRespuesta);
        
        return ResponseEntity.ok(opcionRespuestaLista);
    }
}
