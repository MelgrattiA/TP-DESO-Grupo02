package com.CapitalHumano.trabajointegrador.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaBusquedaDTO;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.repository.OpcionRespuestaDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class GestorOpcionRespuesta 
{
    private final OpcionRespuestaDAO opcionRespuestaDAO;

    public List<OpcionRespuestaBusquedaDTO> buscarOpcionRespuesta(String nombre)
    {
        List<OpcionRespuesta> resultado;

        if(nombre == null || nombre.isEmpty() || nombre.isBlank())
            resultado = opcionRespuestaDAO.findByEliminadoFalseOrderByIdOpcionRespuestaAsc();
        else
            resultado = opcionRespuestaDAO.findByNombreContainingIgnoreCaseAndEliminadoFalseOrderByIdOpcionRespuestaAsc(nombre.trim());

        return resultado.stream().map(op -> new OpcionRespuestaBusquedaDTO(
                op.getNombre(),
                op.getDescripcion()
        ))
        .toList();
    }
}