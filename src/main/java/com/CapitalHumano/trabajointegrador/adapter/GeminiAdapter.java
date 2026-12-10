package com.CapitalHumano.trabajointegrador.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import com.CapitalHumano.trabajointegrador.dto.CrearPreguntaRequest;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.entity.ItemOpcion;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.repository.ItemOpcionDAO;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GeminiAdapter implements AsistenteIA {

    private final ItemOpcionDAO itemOpcionDAO;

    @Override
    public CrearPreguntaRequest generarPreguntaIA(Competencia competencia, Factor factor, String descripcion, OpcionRespuesta opcionRespuesta) {
        

        String prompt = "Devolve exclusivamente un JSON del siguiente prompt:
            Actuá como un especialista en Recursos Humanos para generar una pregunta "
        

    }

    private String generarContexto(Competencia competencia, Factor factor, String descripcion, OpcionRespuesta opcionRespuesta){
        //Obtenemos los items de la opción respuesta
        List<ItemOpcion> items = itemOpcionDAO.findByOpcionRespuestaIdOpcionRespuestaAndOpcionRespuestaEliminadoFalseOrderByOrdenVisualizacionAsc(opcionRespuesta.getIdOpcionRespuesta());
        
        //Obtenemos todos los datos para formular el prompt
        String nomCompetencia = competencia.getNombre();
        String desCompetencia = competencia.getDescripcion();
        String nomFactor = factor.getNombre();
        String desFactor = factor.getDescripcion();
        String nomOpRespuesta = opcionRespuesta.getNombre();
        List<String> desItems = items.stream().map(item -> item.getDescripcion()).toList();

        String textoDescripcion = (descripcion != null && !descripcion.isBlank())
                ? "Descripción ingresada por el usuario: \"" + descripcion.trim() + "\"\n"
                : "";

        return "Competencia: \"" + nomCompetencia + "\" con la descripción: \"" + desCompetencia + "\"\n" +
            "Factor: \"" + nomFactor + "\" con la descripción: \"" + desFactor + "\"\n" +
            textoDescripcion +
            "Con opción de respuesta \"" + nomOpRespuesta +"\" que contiene los items:\n" + String.join("\n -", desItems);
    }
}
