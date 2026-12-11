package com.CapitalHumano.trabajointegrador.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaBusquedaDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaRequestDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaResponseDTO;
import com.CapitalHumano.trabajointegrador.service.GestorOpcionRespuesta;

import jakarta.validation.Valid;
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

    @PostMapping
    public ResponseEntity<OpcionRespuestaResponseDTO> crearOpcionRespuesta(@Valid @RequestBody OpcionRespuestaRequestDTO opcionNueva) 
    {
        OpcionRespuestaResponseDTO opcionRespuestaCreada = gestorOpcionRespuesta.crearOpcionRespuesta(opcionNueva);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(opcionRespuestaCreada);
    }


    @PostMapping("/restaurar")
    public ResponseEntity<OpcionRespuestaResponseDTO> restaurarOpcionRespuestaEliminada(@Valid @RequestBody OpcionRespuestaRequestDTO opcionARestaurar)
    {
        OpcionRespuestaResponseDTO opcionRespuestaRestaurada = gestorOpcionRespuesta.restaurarOpcionRespuestaEliminada(opcionARestaurar);
        
        return ResponseEntity.ok(opcionRespuestaRestaurada);
    }
}
