package com.CapitalHumano.trabajointegrador.adapter;

import java.util.List;
import java.util.Map;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.CapitalHumano.trabajointegrador.dto.CrearPreguntaRequest;
import com.CapitalHumano.trabajointegrador.dto.PonderacionItemRequest;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.entity.ItemOpcion;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.repository.ItemOpcionDAO;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class GeminiAdapter implements AsistenteIA {

    private static final Logger LOGGER = LoggerFactory.getLogger(GeminiAdapter.class);

    private final ItemOpcionDAO itemOpcionDAO;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    //RestClient usado para comunicarse con la api
    private final RestClient restClient = RestClient.create();

    //ObjectMapper usado para convertir la respuesta(JSON) a RespuestaIA
    private final ObjectMapper objectMapper = new ObjectMapper();

    //Record auxiliar interno para mapear únicamente los campos que genera Gemini
    private record RespuestaIA(
            String nombre,
            String pregunta,
            String descripcion,
            List<PonderacionItemRequest> ponderaciones){}

    @Override
    public CrearPreguntaRequest generarPreguntaIA(Competencia competencia, Factor factor, String descripcion, OpcionRespuesta opcionRespuesta) {
        //Generamos el contexto para la pregunta
        String contexto = generarContexto(competencia, factor, descripcion, opcionRespuesta);

        //Creamos el string que irá en el prompt para indicar si genera la descripción o no 
        boolean tieneDescripcion = descripcion != null && !descripcion.isBlank();
        String instruccionDescripcion = tieneDescripcion
                ? "Conservá exactamente la descripción provista en el contexto."
                : "Generá una descripción clara del objetivo de la pregunta (String máximo 500 caracteres).";

        //Construimos el prompt pasandole el contexto y las instrucciones de la descripción
        String prompt = """
            Actuá como un especialista en Recursos Humanos y diseñá una pregunta de evaluación para un candidato a un puesto.
            Devolvé exclusivamente un objeto JSON válido que respete esta estructura exacta:
            {
                "nombre": "Título breve de la pregunta (máximo 100 caracteres)",
                "pregunta": "Enunciado de la pregunta dirigida al candidato (máximo 150 caracteres)",
                "descripcion": "Descripción de la pregunta (máximo 500 caracteres)",
                "ponderaciones": [
                    {
                      "idItemOpcion": 1,
                      "ponderacion": 2.5
                    }
                  ]
            }
            Reglas obligatorias:
            - "nombre": String de hasta 100 caracteres.
            - "pregunta": String de hasta 150 caracteres.
            - "descripcion": %s
            - "ponderaciones": Debe contener exactamente la cantidad de elementos correspondientes a los ítems listados abajo, respetando sus "idItemOpcion" numéricos (Long).
            - Cada "ponderacion" debe ser un número decimal o entero entre 0 y 10 (inclusive).
            - La suma de todas las "ponderacion" de la lista "ponderaciones" debe ser exactamente igual a 10.

            Datos de contexto:
            %s
            """.formatted(instruccionDescripcion, contexto);
        
        try{
            //Construimos el Map de la forma exijida por gemini
            /* generationConfig: genera la configuración de comportamiento
                            -"responseMimeType", "application/json": indica que debe devolver exclusivamente la respuesta en JSON
                            -"temperature" indica el nivel de creatividad del modelo de 0.0 a 2.0 de más serio a más creativo
            */
            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    ),
                    "generationConfig", Map.of( 
                            "responseMimeType", "application/json",
                            "temperature", 0.4
                    )
            );

            //Llamamos a la API de Gemini
            String respuesta = restClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                .body(String.class);
            
            //Obtenemos el JsonNode que nos permitira navegar el JSON
            JsonNode root = objectMapper.readTree(respuesta);
            //Navegamos el JSON para obtener nuestra respuesta
            String jsonGenerado = root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                .asString();
            
            //Deserializamos el JSON generado 
            RespuestaIA ia = objectMapper.readValue(jsonGenerado, RespuestaIA.class);

            //Nos aseguramos que se cumplan los límites, caso contrario límitamos la respuesta
            String nombreFinal = limitarTexto(ia.nombre(), 100);
            String preguntaFinal = limitarTexto(ia.pregunta(), 150);
            String descripcionFinal = tieneDescripcion ? descripcion : limitarTexto(ia.descripcion(), 500);

            //Construimos y devolvemos la pregunta
            return new CrearPreguntaRequest(
                competencia.getCodigo(), 
                factor.getCodigo(), 
                nombreFinal, 
                preguntaFinal, 
                descripcionFinal, 
                opcionRespuesta.getIdOpcionRespuesta(), 
                ia.ponderaciones()
            );


        } catch (Exception e){
            LOGGER.error("Error al comunicarse con el servicio de IA", e);
            throw new RuntimeException("Ocurrió un error al comunicarse con el servicio de IA. Intente nuevamente más tarde", e);
        }

    }

    //Función para generar el string que va a dar el contexto dado por los argumentos
    private String generarContexto(Competencia competencia, Factor factor, String descripcion, OpcionRespuesta opcionRespuesta){
        //Obtenemos los items de la opción respuesta
        List<ItemOpcion> items = itemOpcionDAO.findByOpcionRespuestaIdOpcionRespuestaAndOpcionRespuestaEliminadoFalseOrderByOrdenVisualizacionAsc(opcionRespuesta.getIdOpcionRespuesta());
        
        //Obtenemos todos los datos para formular el prompt
        String nomCompetencia = competencia.getNombre();
        String desCompetencia = competencia.getDescripcion();
        String nomFactor = factor.getNombre();
        String desFactor = factor.getDescripcion();
        String nomOpRespuesta = opcionRespuesta.getNombre();
        
        
        List<String> desItems = items.stream()
                .map(item -> " - idItemOpcion: " + item.getIdItemOpcion()
                        + " | descripción: \"" + item.getDescripcion() + "\"")
                .toList();

        String textoDescripcion = (descripcion != null && !descripcion.isBlank())
                ? "Descripción ingresada por el usuario: \"" + descripcion.trim() + "\"\n"
                : "";

        return "Competencia: \"" + nomCompetencia + "\" con la descripción: \"" + desCompetencia + "\"\n" +
            "Factor: \"" + nomFactor + "\" con la descripción: \"" + desFactor + "\"\n" +
            textoDescripcion +
            "Con opción de respuesta \"" + nomOpRespuesta + "\" que contiene exactamente " + desItems.size() + " item/s:\n" +
            String.join("\n", desItems);
    }

    private String limitarTexto(String texto, int max) {
        if (texto == null) {
            return null;
        }

        String limpio = texto.trim();
        return limpio.length() <= max ? limpio : limpio.substring(0, max);
    }
}
