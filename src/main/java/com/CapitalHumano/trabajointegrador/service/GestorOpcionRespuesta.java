package com.CapitalHumano.trabajointegrador.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.dto.ItemOpcionRespuestaRequestDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaBusquedaDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaRequestDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaResponseDTO;
import com.CapitalHumano.trabajointegrador.entity.ItemOpcion;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.repository.ItemOpcionDAO;
import com.CapitalHumano.trabajointegrador.repository.OpcionRespuestaDAO;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class GestorOpcionRespuesta 
{
    private final OpcionRespuestaDAO opcionRespuestaDAO;
    private final ItemOpcionDAO itemOpcionDAO;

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

    @Transactional
    public OpcionRespuestaResponseDTO crearOpcionRespuesta(OpcionRespuestaRequestDTO opcionNueva)
    {
        if(!(opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoFalse(opcionNueva.getNombre().trim()).isEmpty()))
            throw new IllegalArgumentException("Ya existe una opción de respuesta con el mismo nombre.");

        if(!opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoTrue(opcionNueva.getNombre().trim()).isEmpty())
            throw new IllegalArgumentException("Ya existe una opción de respuesta que ha sido eliminada. Desea Restaurarla?");

        List<ItemOpcionRespuestaRequestDTO> opciones = opcionNueva.getOpciones();

        Set<Integer> ordenesVistos = new HashSet<>();

        Set<String> descripciones = new HashSet<>();
        
        String descNormalizada;

        int cantidadOpciones = opcionNueva.getOpciones().size();

        for(int i=0; i < cantidadOpciones; i++)
        {
            descNormalizada = opciones.get(i).getDescripcion()
                    .trim()
                    .toUpperCase();

            if(!descripciones.add(descNormalizada))
                throw new IllegalArgumentException("Las descripciones de las opciones no pueden repetirse.");


            if(opciones.get(i).getOrdenVisualizacion() < 1 || opciones.get(i).getOrdenVisualizacion() > cantidadOpciones)
                throw new IllegalArgumentException("Los números de orden de visualización deben estar entre 1 y " + cantidadOpciones + ".");
            
            if(!ordenesVistos.add(opciones.get(i).getOrdenVisualizacion()))
                throw new IllegalArgumentException("Los números de orden de visualización no pueden repetirse.");
        }
      
        //si pasa el filtro de validaciones, se guardan la opción de respuesta y sus ítems
        OpcionRespuesta opcionRespuesta = new OpcionRespuesta();
        opcionRespuesta.setNombre(
                opcionNueva.getNombre().trim().toUpperCase());
        opcionRespuesta.setDescripcion(
                opcionNueva.getDescripcion().trim().toUpperCase());
        opcionRespuesta.setEliminado(false);


        OpcionRespuesta opcionRespuestaGuardada = opcionRespuestaDAO.save(opcionRespuesta);
        
        for(int i=0; i < cantidadOpciones; i++)
        {
            ItemOpcion itemOpcion = new ItemOpcion();
            
            itemOpcion.setOpcionRespuesta(opcionRespuestaGuardada);
            
            itemOpcion.setOrdenVisualizacion(opciones.get(i).getOrdenVisualizacion());
            
            itemOpcion.setDescripcion(opciones.get(i).getDescripcion()
                    .trim()
                    .toUpperCase());
            
            itemOpcionDAO.save(itemOpcion);
        }

        return new OpcionRespuestaResponseDTO(
                opcionRespuestaGuardada.getIdOpcionRespuesta(),
                opcionRespuestaGuardada.getNombre(),
                opcionRespuestaGuardada.getDescripcion()
        );
       
    }

    @Transactional
    public OpcionRespuestaResponseDTO restaurarOpcionRespuestaEliminada(OpcionRespuestaRequestDTO opcionNueva)
    {
        if (opcionNueva == null || opcionNueva.getNombre() == null || opcionNueva.getNombre().isBlank()) 
            throw new IllegalArgumentException("El nombre es obligatorio para restaurar la opción de respuesta.");

        List<OpcionRespuesta> opcionesEliminadas = opcionRespuestaDAO.findByNombreIgnoreCaseAndEliminadoTrue(opcionNueva.getNombre().trim());
        
        if(opcionesEliminadas.isEmpty())
            throw new IllegalArgumentException("No existe una opción de respuesta eliminada con el mismo nombre.");

        OpcionRespuesta opcionRespuesta = opcionesEliminadas.get(0);
        opcionRespuesta.setEliminado(false);

        OpcionRespuesta opcionRespuestaGuardada = opcionRespuestaDAO.save(opcionRespuesta);
        
        return new OpcionRespuestaResponseDTO(
                opcionRespuestaGuardada.getIdOpcionRespuesta(),
                opcionRespuestaGuardada.getNombre(),
                opcionRespuestaGuardada.getDescripcion()
        );
    }
}