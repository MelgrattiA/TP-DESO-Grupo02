package com.CapitalHumano.trabajointegrador.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.dto.CaracteristicaPuestoDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaDTO;
import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Puesto;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.PuestoDAO;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class GestorPuesto {
    private final PuestoDAO puestoDAO;
    private final CompetenciaDAO competenciaDAO;
    
    //Funcion para buscar los puestos si tiene algun fitro 
    public List<PuestoDTO> buscarPuestos(String codigo, String nombre, String empresa){
        //Normalizamos los argumentos de entrada
        String codigoFiltro = normalizarFiltro(codigo);
        String nombreFiltro = normalizarFiltro(nombre);
        String empresaFiltro = normalizarFiltro(empresa);

        //Si no se ingreso ningún argumento tira la excepción
        if (codigoFiltro == null && nombreFiltro == null && empresaFiltro == null) {
            throw new IllegalArgumentException("Debe ingresar al menos un criterio de búsqueda");
        }

        //Buscamos los puestos según los argumentos filtrados
        List<Puesto> puestos = puestoDAO.buscarPuestos(codigoFiltro, nombreFiltro, empresaFiltro);

        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>();

        //Construimos la lista de DTOs
        for(Puesto p: puestos){
            puestoDTOs.add(obtenPuestoDTO(p));
        }

        return puestoDTOs;
    }

    //Función para normalizar los filtros de busqueda
    private String normalizarFiltro(String filtro) {
        return filtro == null || filtro.isBlank() ? null : filtro.trim();
    }

    //Función para construir el DTO
    private PuestoDTO obtenPuestoDTO(Puesto puesto){
        return PuestoDTO.builder()
            .codigo(puesto.getCodigoPuesto())
            .nombre(puesto.getNombrePuesto())
            .empresa(puesto.getEmpresa())
        .build();
    }

    //Funcion para obtener todas las competencias activas y devolverlas en una lista de DTOs de competencias
    public List<CompetenciaDTO> obtenerCompetencias () {
        //Obtenemos todas las competencias
        List<Competencia> competencias = competenciaDAO.findByEliminadoFalseOrderByCodigoAsc();

        List<CompetenciaDTO> competenciaDTOs = new ArrayList<CompetenciaDTO>();

        //Construimos los DTOs
        for(Competencia c: competencias){
            competenciaDTOs.add(obtenerCompetenciaDTO(c));
        }

        return competenciaDTOs;
    }

    private CompetenciaDTO obtenerCompetenciaDTO (Competencia competencia){
        return CompetenciaDTO.builder()
            .codigo(competencia.getCodigo())
            .nombre(competencia.getNombre())
        .build();
    }

    //Función para crear el puesto con sus caracteristicas
    @Transactional 
    public void crearPuesto (String codigo, String nombre, String descripcion, String empresa, List<CaracteristicaPuestoDTO> caracteristicaPuestoDTOs){
        //Normalizamos los argumentos de entrada
        String codigoFiltro = normalizarFiltro(codigo);
        String nombreFiltro = normalizarFiltro(nombre);
        String empresaFiltro = normalizarFiltro(empresa);
        String descripcionFiltro = normalizarFiltro(descripcion);

        validarCampos(codigoFiltro, nombreFiltro, descripcionFiltro, empresaFiltro, caracteristicaPuestoDTOs);
    }

    private void validarCampos(String codigo, String nombre, String descripcion, String empresa, List<CaracteristicaPuestoDTO> caracteristicaPuestoDTOs){
        Map<String, Boolean> filtro = new LinkedHashMap<String, Boolean>();
        //Agregamos el string con el nombre del campo y un booleano que indica su presencia
        filtro.put("Código", codigo == null);
        filtro.put("Nombre del Puesto", nombre == null);
        filtro.put("Descripción", descripcion == null);
        filtro.put("Empresa", empresa == null);
        filtro.put("Código", codigo == null);
        filtro.put("Características del Puesto", caracteristicaPuestoDTOs == null || caracteristicaPuestoDTOs.isEmpty());

        String faltantes = filtro.entrySet().stream()
            .filter(Map.Entry::getValue)
            .map(Map.Entry::getKey)
        .collect(Collectors.joining(", "));

        if(!faltantes.isEmpty()){
            throw new IllegalArgumentException("Faltan ingresar datos en los campos: " + faltantes);
        }
    
    }
}
