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

import com.CapitalHumano.trabajointegrador.dto.AltaPuestoDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaDTO;
import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.service.GestorPuesto;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/puestos")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class PuestoController {
    private final GestorPuesto gestorPuesto;

    //GESTOR PUESTO

    //Función para obtener los puestos según los filtros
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

    //ALTA PUESTO

    //Función para obtener las competencias activas
    @GetMapping("/competencias")
    public ResponseEntity<List<CompetenciaDTO>> obtenerCompetencias(){
        return ResponseEntity.ok(gestorPuesto.obtenerCompetencias());
    }

    //Función para crear un nuevo puesto
    @PostMapping("/nuevo")
    public ResponseEntity<?> crearPuesto(@RequestBody(required = false) AltaPuestoDTO altaPuestoDTO){
        /*Como necesitamos saber los campos faltantes en caso de no venir el dto creamos uno con los campos nulos 
        Caso contrario pasa el dto 
        */
        AltaPuestoDTO dto = (altaPuestoDTO != null) ? altaPuestoDTO : new AltaPuestoDTO();

        try{
            //Pasamos los datos del dto a crear puesto
            gestorPuesto.crearPuesto(
                dto.getCodigo(),
                dto.getNombre(),
                dto.getDescripcion(), 
                dto.getEmpresa(),
                dto.getCaracteristicas()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body("El puesto " + dto.getNombre().trim() + " se ha creado correctamente");
        } catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
}
