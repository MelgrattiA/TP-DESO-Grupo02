package com.CapitalHumano.trabajointegrador.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.CapitalHumano.trabajointegrador.dto.EvaluacionesResponse;
import com.CapitalHumano.trabajointegrador.dto.PuestoOrdenMeritoDTO;
import com.CapitalHumano.trabajointegrador.dto.ReporteOrdenMeritoDTO;
import com.CapitalHumano.trabajointegrador.service.GestorOrdenMerito;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orden-merito")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class OrdenMeritoController {

    private final GestorOrdenMerito gestorOrdenMerito;
    //busca los puestos por codigo, nombre y/o empresa, si no ingresa ninguno de los tres,
    //informa al usuario que debe ingresar al menos uno de los tres parametros
    @GetMapping("/puestos")
    public List<PuestoOrdenMeritoDTO> buscarPuestos(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String empresa) {
        return gestorOrdenMerito.buscarPuestos(codigo, nombre, empresa);
    }

    //obtiene las evaluaciones para un puesto específico
    @GetMapping("/puestos/{codigoPuesto}/evaluaciones")
    public List<EvaluacionesResponse> obtenerEvaluaciones(@PathVariable String codigoPuesto) {
        return gestorOrdenMerito.obtenerEvaluaciones(codigoPuesto);
    }

    //genera el reporte de orden de mérito para un puesto específico
    @GetMapping("/puestos/{codigoPuesto}/reporte")
    public ReporteOrdenMeritoDTO generarReporte(@PathVariable String codigoPuesto, @RequestParam(required = false) List<Long> numeroEvaluaciones) 
    {
        if(numeroEvaluaciones == null || numeroEvaluaciones.isEmpty()) 
            return gestorOrdenMerito.generarReporteOrdenMeritoParaTodos(codigoPuesto);

        return gestorOrdenMerito.generarReporteOrdenMeritoPorEvaluaciones(codigoPuesto, numeroEvaluaciones);
    }
}
