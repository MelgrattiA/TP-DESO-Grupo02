package com.CapitalHumano.trabajointegrador.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.entity.Puesto;
import com.CapitalHumano.trabajointegrador.repository.PuestoDAO;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class GestorPuesto {
    private final PuestoDAO puestoDAO;
    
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
}
