package com.CapitalHumano.trabajointegrador.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.CapitalHumano.trabajointegrador.adapter.AsistenteIA;
import com.CapitalHumano.trabajointegrador.dto.CandidatoRestauracionPreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.ConflictoPreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.CrearPreguntaRequest;
import com.CapitalHumano.trabajointegrador.dto.FactorCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.ItemOpcionCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.OpcionRespuestaCatalogoDTO;
import com.CapitalHumano.trabajointegrador.dto.PonderacionItemRequest;
import com.CapitalHumano.trabajointegrador.dto.PonderacionItemResponseDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaCreadaDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaDetalleDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaEliminadaRestaurableDTO;
import com.CapitalHumano.trabajointegrador.dto.PreguntaIAEntradaDTO;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.entity.ItemOpcion;
import com.CapitalHumano.trabajointegrador.entity.OpcionRespuesta;
import com.CapitalHumano.trabajointegrador.entity.PonderacionItem;
import com.CapitalHumano.trabajointegrador.entity.Pregunta;
import com.CapitalHumano.trabajointegrador.entity.RegistroEliminacion;
import com.CapitalHumano.trabajointegrador.exception.PreguntaConflictoException;
import com.CapitalHumano.trabajointegrador.exception.PreguntaNoEncontradaException;
import com.CapitalHumano.trabajointegrador.exception.RecursoCatalogoNoEncontradoException;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.FactorDAO;
import com.CapitalHumano.trabajointegrador.repository.ItemOpcionDAO;
import com.CapitalHumano.trabajointegrador.repository.OpcionRespuestaDAO;
import com.CapitalHumano.trabajointegrador.repository.PonderacionItemDAO;
import com.CapitalHumano.trabajointegrador.repository.PreguntaDAO;
import com.CapitalHumano.trabajointegrador.repository.RegistroEliminacionDAO;
import com.CapitalHumano.trabajointegrador.util.NormalizadorLiteralesPregunta;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class GestorPregunta { 
    private static final BigDecimal PUNTAJE_TOTAL = new BigDecimal("10.00");
    private static final String INDICE_NOMBRE_ACTIVO =
            "uk_pregunta_activa_factor_nombre";
    private static final String INDICE_TEXTO_ACTIVO =
            "uk_pregunta_activa_factor_texto";

    private final PreguntaDAO preguntaDAO;
    private final CompetenciaDAO competenciaDAO;
    private final FactorDAO factorDAO;
    private final OpcionRespuestaDAO opcionRespuestaDAO;
    private final ItemOpcionDAO itemOpcionDAO;
    private final PonderacionItemDAO ponderacionItemDAO;
    private final AsistenteIA asistenteIA;
    private final RegistroEliminacionDAO registroEliminacionDao;

    public List<PreguntaDTO> buscarPreguntas( String competencia, String factor, String pregunta){
        String compFiltro = (competencia == null || competencia.isBlank()) ? null : "%" + competencia.trim().toLowerCase(Locale.ROOT) + "%";
        String factorFiltro = (factor == null || factor.isBlank()) ? null : "%" + factor.trim().toLowerCase(Locale.ROOT) + "%";
        String nombreFiltro = (pregunta == null || pregunta.isBlank()) ? null : "%" + pregunta.trim().toLowerCase(Locale.ROOT) + "%";

        if (compFiltro == null && factorFiltro == null && nombreFiltro == null) {
            throw new IllegalArgumentException("Debe ingresar al menos un criterio de búsqueda.");
        }

        List<Pregunta> preguntaLista = preguntaDAO.buscarPreguntas(compFiltro, factorFiltro, nombreFiltro);
        ArrayList<PreguntaDTO> PreguntaDTOLista = new ArrayList<PreguntaDTO>();

        for (Pregunta p: preguntaLista){
            PreguntaDTOLista.add(generarPreguntaDTO(p));
        }

        return PreguntaDTOLista;

    }

    public PreguntaDTO generarPreguntaDTO(Pregunta pregunta){
        String competencia = pregunta.getFactor().getCompetencia().getNombre();
        String factor = pregunta.getFactor().getNombre();
        String nomPregunta = pregunta.getNombre();
        
        return new PreguntaDTO(pregunta.getCodigo(), competencia, factor, nomPregunta);
    }

    // Arma los datos de edición y sus ponderaciones ordenadas para el formulario.
    @Transactional(readOnly = true)
    public PreguntaDetalleDTO obtenerDetallePregunta(Integer codigoPregunta) {
        if (codigoPregunta == null || codigoPregunta <= 0) {
            throw new IllegalArgumentException(
                    "Debe indicar un código de pregunta válido");
        }

        Pregunta pregunta = preguntaDAO.findByCodigoAndEliminadoFalse(codigoPregunta)
                .orElseThrow(() -> new PreguntaNoEncontradaException(
                        codigoPregunta));
        List<PonderacionItemResponseDTO> ponderaciones =
                ponderacionItemDAO.findByPreguntaCodigoIn(
                                List.of(pregunta.getCodigo()))
                        .stream()
                        .map(ponderacion -> {
                            ItemOpcion item = ponderacion.getItemOpcion();
                            return new PonderacionItemResponseDTO(
                                    item.getIdItemOpcion(),
                                    item.getDescripcion(),
                                    item.getOrdenVisualizacion(),
                                    ponderacion.getPonderacion());
                        })
                        .sorted(Comparator.comparing(
                                PonderacionItemResponseDTO::ordenVisualizacion))
                        .toList();

        Factor factor = pregunta.getFactor();
        Competencia competencia = factor.getCompetencia();
        OpcionRespuesta opcion = pregunta.getOpcionRespuesta();
        return new PreguntaDetalleDTO(
                pregunta.getCodigo(),
                competencia.getCodigo(),
                competencia.getNombre(),
                factor.getCodigo(),
                factor.getNombre(),
                pregunta.getNombre(),
                pregunta.getPregunta(),
                pregunta.getDescripcion(),
                opcion.getIdOpcionRespuesta(),
                opcion.getNombre(),
                ponderaciones);
    }

    public List<CompetenciaCatalogoDTO> listarCompetenciasDisponibles() {
        return competenciaDAO.findByEliminadoFalseOrderByCodigoAsc().stream()
                .map(competencia -> new CompetenciaCatalogoDTO(
                        competencia.getCodigo(),
                        competencia.getNombre()))
                .toList();
    }

    public List<FactorCatalogoDTO> listarFactoresDisponibles(
            Integer codigoCompetencia) {
        Competencia competencia = competenciaDAO.findById(codigoCompetencia)
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new RecursoCatalogoNoEncontradoException(
                        "la competencia",
                        codigoCompetencia));

        return factorDAO
                .findByCompetenciaCodigoAndEliminadoFalseOrderByNroOrdenAsc(
                        competencia.getCodigo())
                .stream()
                .map(factor -> new FactorCatalogoDTO(
                        factor.getCodigo(),
                        factor.getNombre(),
                        factor.getNroOrden()))
                .toList();
    }

    public List<OpcionRespuestaCatalogoDTO> listarOpcionesRespuestaDisponibles() {
        return opcionRespuestaDAO
                .findByEliminadoFalseOrderByIdOpcionRespuestaAsc()
                .stream()
                .map(opcion -> new OpcionRespuestaCatalogoDTO(
                        opcion.getIdOpcionRespuesta(),
                        opcion.getNombre()))
                .toList();
    }

    public List<ItemOpcionCatalogoDTO> listarItemsDisponibles(
            Long idOpcionRespuesta) {
        OpcionRespuesta opcion = opcionRespuestaDAO.findById(idOpcionRespuesta)
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new RecursoCatalogoNoEncontradoException(
                        "la opción de respuesta",
                        idOpcionRespuesta));

        return itemOpcionDAO
                .findByOpcionRespuestaIdOpcionRespuestaOrderByOrdenVisualizacionAsc(
                        opcion.getIdOpcionRespuesta())
                .stream()
                .map(item -> new ItemOpcionCatalogoDTO(
                        item.getIdItemOpcion(),
                        item.getDescripcion(),
                        item.getOrdenVisualizacion()))
                .toList();
    }

    @Transactional
    public PreguntaCreadaDTO crearPregunta(CrearPreguntaRequest solicitud) {
        validarIdentificadores(solicitud);

        //busca la competencia, factor y opción de respuesta en la base de datos
        Competencia competencia = competenciaDAO.findById(solicitud.codigoCompetencia())
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "La competencia no existe o no está disponible"));

        Factor factor = factorDAO.findById(solicitud.codigoFactor())
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "El factor no existe o no está disponible"));

        OpcionRespuesta opcion = opcionRespuestaDAO
                .findById(solicitud.idOpcionRespuesta())
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "La opción de respuesta no existe o no está disponible"));

        String nombre = NormalizadorLiteralesPregunta.normalizarObligatorio(solicitud.nombre());

        String texto = NormalizadorLiteralesPregunta.normalizarObligatorio(solicitud.pregunta());

        String descripcion = NormalizadorLiteralesPregunta.normalizarDescripcion(solicitud.descripcion());

        validarLiterales(nombre, texto, descripcion);

        //verifica que el factor pertenezca a la competencia indicada
        if (factor.getCompetencia() == null
                || !Objects.equals(
                        factor.getCompetencia().getCodigo(),
                        competencia.getCodigo())) {
            throw new IllegalArgumentException(
                    "El factor seleccionado no pertenece a la competencia indicada");
        }

        //busca los items de la opcion de respuesta
        List<ItemOpcion> itemsDeOpcion = itemOpcionDAO
                .findByOpcionRespuestaIdOpcionRespuestaOrderByOrdenVisualizacionAsc(
                        opcion.getIdOpcionRespuesta());
        if (itemsDeOpcion.isEmpty()) {
            throw new IllegalArgumentException(
                    "La opción de respuesta no tiene ítems configurados");
        }

        //crea un mapa con los items de la opción de respuesta, usando su ID como clave
        Map<Long, ItemOpcion> itemsPorId = new LinkedHashMap<>();
        for (ItemOpcion item : itemsDeOpcion) {
            itemsPorId.put(item.getIdItemOpcion(), item);
        }

        //valida las ponderaciones recibidas en la solicitud y las normaliza a dos decimales
        Map<Long, BigDecimal> ponderaciones = validarPonderaciones(solicitud.ponderaciones(),itemsPorId);

        boolean nombreDuplicado = preguntaDAO.buscarPreguntaActivaPorNombreYFactor(nombre,factor.getCodigo()).isPresent();

        boolean textoDuplicado = preguntaDAO.buscarPreguntaActivaPorTextoYFactor(texto,factor.getCodigo()).isPresent();

        //verifica si existe alguna pregunta activa con el mismo nombre o texto para el mismo factor
        if (nombreDuplicado || textoDuplicado) {
            throw crearConflictoActivo(nombreDuplicado, textoDuplicado);
        }

        //verifica si existe alguna pregunta eliminada con el mismo nombre o texto para el mismo factor
        List<Pregunta> eliminadasPorNombre =
                preguntaDAO.buscarPreguntasEliminadasPorNombreYFactor(
                        nombre,
                        factor.getCodigo());
        List<Pregunta> eliminadasPorTexto =
                preguntaDAO.buscarPreguntasEliminadasPorTextoYFactor(
                        texto,
                        factor.getCodigo());
        if (!eliminadasPorNombre.isEmpty() || !eliminadasPorTexto.isEmpty()) {
            throw crearConflictoRestauracion(
                    eliminadasPorNombre,
                    eliminadasPorTexto);
        }

        //crea la nueva pregunta mediante el patron builder y la persiste en la base de datos
        Pregunta nuevaPregunta = Pregunta.builder()
                .nombre(nombre)
                .pregunta(texto)
                .descripcion(descripcion)
                .factor(factor)
                .opcionRespuesta(opcion)
                .eliminado(false)
                .build();

        Pregunta preguntaPersistida;
        try {
            preguntaPersistida = preguntaDAO.saveAndFlush(nuevaPregunta);
        } catch (DataIntegrityViolationException excepcion) {
            String nombreRestriccion = obtenerNombreRestriccion(excepcion);
            if (INDICE_NOMBRE_ACTIVO.equals(nombreRestriccion)) {
                throw crearConflictoActivo(true, false);
            }
            if (INDICE_TEXTO_ACTIVO.equals(nombreRestriccion)) {
                throw crearConflictoActivo(false, true);
            }
            throw excepcion;
        }

        List<PonderacionItem> ponderacionesPersistidas = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entrada : ponderaciones.entrySet()) {
            ponderacionesPersistidas.add(PonderacionItem.builder()
                    .ponderacion(entrada.getValue())
                    .pregunta(preguntaPersistida)
                    .itemOpcion(itemsPorId.get(entrada.getKey()))
                    .build());
        }
        ponderacionItemDAO.saveAllAndFlush(ponderacionesPersistidas);

        List<PonderacionItemResponseDTO> ponderacionesRespuesta =
                ponderaciones.entrySet().stream()
                        .map(entrada -> {
                            ItemOpcion item = itemsPorId.get(entrada.getKey());
                            return new PonderacionItemResponseDTO(
                                    item.getIdItemOpcion(),
                                    item.getDescripcion(),
                                    item.getOrdenVisualizacion(),
                                    entrada.getValue());
                        })
                        .sorted(Comparator.comparing(
                                PonderacionItemResponseDTO::ordenVisualizacion))
                        .toList();

        return new PreguntaCreadaDTO(
                preguntaPersistida.getCodigo(),
                competencia.getCodigo(),
                factor.getCodigo(),
                preguntaPersistida.getNombre(),
                preguntaPersistida.getPregunta(),
                preguntaPersistida.getDescripcion(),
                opcion.getIdOpcionRespuesta(),
                ponderacionesRespuesta);
    }

    @Transactional
    public PreguntaCreadaDTO modificarPregunta(
            CrearPreguntaRequest preguntaModificada,
            Integer codigoPregunta) {
        validarIdentificadores(preguntaModificada);

        if (codigoPregunta == null || codigoPregunta <= 0) {
            throw new IllegalArgumentException(
                    "Debe indicar un código de pregunta válido");
        }

        Pregunta preguntaOriginal = preguntaDAO.findByCodigoAndEliminadoFalse(
                        codigoPregunta)
                .orElseThrow(() -> new PreguntaNoEncontradaException(
                        codigoPregunta));

        Competencia competencia = competenciaDAO.findById(preguntaModificada.codigoCompetencia())
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "La competencia no existe o no está disponible"));

        Factor factor = factorDAO.findById(preguntaModificada.codigoFactor())
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "El factor no existe o no está disponible"));

        if (!Objects.equals(
                factor.getCodigo(),
                preguntaOriginal.getFactor().getCodigo())) {
            throw new IllegalArgumentException(
                    "No se puede modificar el factor de la pregunta");
        }

        OpcionRespuesta opcion = opcionRespuestaDAO
                .findById(preguntaModificada.idOpcionRespuesta())
                .filter(entidad -> !Boolean.TRUE.equals(entidad.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "La opción de respuesta no existe o no está disponible"));
        String nombre = NormalizadorLiteralesPregunta.normalizarObligatorio(preguntaModificada.nombre());

        String texto = NormalizadorLiteralesPregunta.normalizarObligatorio(preguntaModificada.pregunta());

        String descripcion = NormalizadorLiteralesPregunta.normalizarDescripcion(preguntaModificada.descripcion());

        validarLiterales(nombre, texto, descripcion);

        //verifica que el factor pertenezca a la competencia indicada
        if (factor.getCompetencia() == null
                || !Objects.equals(
                        factor.getCompetencia().getCodigo(),
                        competencia.getCodigo())) {
            throw new IllegalArgumentException(
                    "El factor seleccionado no pertenece a la competencia indicada");
        }

        //busca los items de la opcion de respuesta
        List<ItemOpcion> itemsDeOpcion = itemOpcionDAO
                .findByOpcionRespuestaIdOpcionRespuestaOrderByOrdenVisualizacionAsc(
                        opcion.getIdOpcionRespuesta());
        if (itemsDeOpcion.isEmpty()) {
            throw new IllegalArgumentException(
                    "La opción de respuesta no tiene ítems configurados");
        }

        //crea un mapa con los items de la opción de respuesta, usando su ID como clave
        Map<Long, ItemOpcion> itemsPorId = new LinkedHashMap<>();
        for (ItemOpcion item : itemsDeOpcion) {
            itemsPorId.put(item.getIdItemOpcion(), item);
        }

        //valida las ponderaciones recibidas en la solicitud y las normaliza a dos decimales
        Map<Long, BigDecimal> ponderaciones = validarPonderaciones(preguntaModificada.ponderaciones(),itemsPorId);

        // Excluye la pregunta actual para permitir conservar sus valores.
        boolean nombreDuplicado = preguntaDAO.buscarPreguntaActivaPorNombreYFactor(
                        nombre,
                        factor.getCodigo())
                .filter(otraPregunta -> !Objects.equals(
                        otraPregunta.getCodigo(),
                        preguntaOriginal.getCodigo()))
                .isPresent();
        boolean textoDuplicado = preguntaDAO.buscarPreguntaActivaPorTextoYFactor(
                        texto,
                        factor.getCodigo())
                .filter(otraPregunta -> !Objects.equals(
                        otraPregunta.getCodigo(),
                        preguntaOriginal.getCodigo()))
                .isPresent();
        if (nombreDuplicado || textoDuplicado) {
            throw crearConflictoActivo(nombreDuplicado, textoDuplicado);
        }

        // Las coincidencias eliminadas se informan sin ofrecer restauración.
        List<Pregunta> eliminadasPorNombre =
                preguntaDAO.buscarPreguntasEliminadasPorNombreYFactor(
                        nombre,
                        factor.getCodigo());
        List<Pregunta> eliminadasPorTexto =
                preguntaDAO.buscarPreguntasEliminadasPorTextoYFactor(
                        texto,
                        factor.getCodigo());
        if (!eliminadasPorNombre.isEmpty() || !eliminadasPorTexto.isEmpty()) {
            throw crearConflictoEliminada(
                    !eliminadasPorNombre.isEmpty(),
                    !eliminadasPorTexto.isEmpty());
        }

        // Actualiza los datos y reemplaza las ponderaciones en la misma transacción.
        preguntaOriginal.setNombre(nombre);
        preguntaOriginal.setPregunta(texto);
        preguntaOriginal.setDescripcion(descripcion);
        preguntaOriginal.setOpcionRespuesta(opcion);

        Pregunta preguntaPersistida;
        try {
            preguntaPersistida = preguntaDAO.saveAndFlush(preguntaOriginal);
        } catch (DataIntegrityViolationException excepcion) {
            String nombreRestriccion = obtenerNombreRestriccion(excepcion);
            if (INDICE_NOMBRE_ACTIVO.equals(nombreRestriccion)) {
                throw crearConflictoActivo(true, false);
            }
            if (INDICE_TEXTO_ACTIVO.equals(nombreRestriccion)) {
                throw crearConflictoActivo(false, true);
            }
            throw excepcion;
        }

        ponderacionItemDAO.deleteAllByPreguntaCodigo(preguntaOriginal.getCodigo());
        ponderacionItemDAO.flush();

        List<PonderacionItem> ponderacionesPersistidas = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entrada : ponderaciones.entrySet()) {
            ponderacionesPersistidas.add(PonderacionItem.builder()
                    .ponderacion(entrada.getValue())
                    .pregunta(preguntaPersistida)
                    .itemOpcion(itemsPorId.get(entrada.getKey()))
                    .build());
        }
        ponderacionItemDAO.saveAllAndFlush(ponderacionesPersistidas);

        List<PonderacionItemResponseDTO> ponderacionesRespuesta =
                ponderaciones.entrySet().stream()
                        .map(entrada -> {
                            ItemOpcion item = itemsPorId.get(entrada.getKey());
                            return new PonderacionItemResponseDTO(
                                    item.getIdItemOpcion(),
                                    item.getDescripcion(),
                                    item.getOrdenVisualizacion(),
                                    entrada.getValue());
                        })
                        .sorted(Comparator.comparing(
                                PonderacionItemResponseDTO::ordenVisualizacion))
                        .toList();

        return new PreguntaCreadaDTO(
                preguntaPersistida.getCodigo(),
                competencia.getCodigo(),
                factor.getCodigo(),
                preguntaPersistida.getNombre(),
                preguntaPersistida.getPregunta(),
                preguntaPersistida.getDescripcion(),
                opcion.getIdOpcionRespuesta(),
                ponderacionesRespuesta);
    }


    @Transactional
    public CandidatoRestauracionPreguntaDTO restaurarPregunta(
            Integer codigoPregunta) {
        if (codigoPregunta == null || codigoPregunta <= 0) {
            throw new IllegalArgumentException(
                    "Debe indicar un código de pregunta válido");
        }

        Pregunta pregunta = preguntaDAO.buscarPorCodigoConBloqueoEscritura(
                        codigoPregunta)
                .orElseThrow(() -> new PreguntaNoEncontradaException(
                        codigoPregunta));
        if (!Boolean.TRUE.equals(pregunta.getEliminado())) {
            throw new PreguntaConflictoException(new ConflictoPreguntaDTO(
                    "PREGUNTA_YA_RESTAURADA",
                    "ESTADO",
                    "La pregunta ya fue restaurada",
                    null));
        }

        String nombreNormalizado =
                NormalizadorLiteralesPregunta.normalizarObligatorio(
                        pregunta.getNombre());
        String textoNormalizado =
                NormalizadorLiteralesPregunta.normalizarObligatorio(
                        pregunta.getPregunta());
        Integer codigoFactor = pregunta.getFactor().getCodigo();

        boolean nombreDuplicado =
                preguntaDAO.buscarPreguntaActivaPorNombreYFactor(
                        nombreNormalizado,
                        codigoFactor).isPresent();
        boolean textoDuplicado =
                preguntaDAO.buscarPreguntaActivaPorTextoYFactor(
                        textoNormalizado,
                        codigoFactor).isPresent();
        if (nombreDuplicado || textoDuplicado) {
            throw crearConflictoActivo(nombreDuplicado, textoDuplicado);
        }

        pregunta.setEliminado(false);
        try {
            preguntaDAO.saveAndFlush(pregunta);
        } catch (DataIntegrityViolationException excepcion) {
            String nombreRestriccion = obtenerNombreRestriccion(excepcion);
            if (INDICE_NOMBRE_ACTIVO.equals(nombreRestriccion)) {
                throw crearConflictoActivo(true, false);
            }
            if (INDICE_TEXTO_ACTIVO.equals(nombreRestriccion)) {
                throw crearConflictoActivo(false, true);
            }
            throw excepcion;
        }

        List<PonderacionItem> ponderaciones =
                ponderacionItemDAO.findByPreguntaCodigoIn(
                        List.of(pregunta.getCodigo()));
        return crearCandidatoRestauracion(pregunta, ponderaciones);
    }

    private void validarIdentificadores(CrearPreguntaRequest solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException(
                    "La solicitud de creación no puede ser nula");
        }
        if (solicitud.codigoCompetencia() == null
                || solicitud.codigoCompetencia() <= 0) {
            throw new IllegalArgumentException(
                    "Debe indicar una competencia válida");
        }
        if (solicitud.codigoFactor() == null || solicitud.codigoFactor() <= 0) {
            throw new IllegalArgumentException("Debe indicar un factor válido");
        }
        if (solicitud.idOpcionRespuesta() == null
                || solicitud.idOpcionRespuesta() <= 0) {
            throw new IllegalArgumentException(
                    "Debe indicar una opción de respuesta válida");
        }
    }

    private void validarLiterales(
            String nombre,
            String texto,
            String descripcion) {
        if (nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (nombre.length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre normalizado no puede exceder 100 caracteres");
        }
        if (texto.isBlank()) {
            throw new IllegalArgumentException("El texto de la pregunta es obligatorio");
        }
        if (texto.length() > 150) {
            throw new IllegalArgumentException(
                    "El texto normalizado no puede exceder 150 caracteres");
        }
        if (descripcion != null && descripcion.length() > 500) {
            throw new IllegalArgumentException(
                    "La descripción normalizada no puede exceder 500 caracteres");
        }
    }

    private Map<Long, BigDecimal> validarPonderaciones(
            List<PonderacionItemRequest> recibidas,
            Map<Long, ItemOpcion> itemsPorId) {
        if (recibidas == null || recibidas.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe informar las ponderaciones de todos los ítems");
        }

        Map<Long, BigDecimal> normalizadas = new LinkedHashMap<>();
        BigDecimal suma = BigDecimal.ZERO;
        for (PonderacionItemRequest recibida : recibidas) {
            if (recibida == null) {
                throw new IllegalArgumentException(
                        "La lista no puede contener ponderaciones nulas");
            }
            Long idItem = recibida.idItemOpcion();
            if (idItem == null || idItem <= 0) {
                throw new IllegalArgumentException(
                        "Cada ponderación debe identificar un ítem válido");
            }
            if (normalizadas.containsKey(idItem)) {
                throw new IllegalArgumentException(
                        "No se puede ponderar dos veces el mismo ítem");
            }
            if (!itemsPorId.containsKey(idItem)) {
                throw new IllegalArgumentException(
                        "Uno de los ítems no pertenece a la opción seleccionada");
            }
            BigDecimal valor = recibida.ponderacion();
            if (valor == null) {
                throw new IllegalArgumentException(
                        "La ponderación de cada ítem es obligatoria");
            }
            if (valor.signum() < 0) {
                throw new IllegalArgumentException(
                        "Las ponderaciones no pueden ser negativas");
            }

            BigDecimal normalizado;
            try {
                normalizado = valor.setScale(2, RoundingMode.UNNECESSARY);
            } catch (ArithmeticException excepcion) {
                throw new IllegalArgumentException(
                        "La ponderación no puede requerir redondeo a dos decimales",
                        excepcion);
            }
            normalizadas.put(idItem, normalizado);
            suma = suma.add(normalizado);
        }

        for (Long idItem : itemsPorId.keySet()) {
            if (!normalizadas.containsKey(idItem)) {
                throw new IllegalArgumentException(
                        "Debe incluir exactamente una ponderación por cada ítem");
            }
        }
        if (suma.compareTo(PUNTAJE_TOTAL) != 0) {
            throw new IllegalArgumentException(
                    "La suma de las ponderaciones debe ser exactamente 10.00");
        }
        return normalizadas;
    }

    private PreguntaConflictoException crearConflictoActivo(
            boolean nombreDuplicado,
            boolean textoDuplicado) {
        String campo = campoCoincidencia(nombreDuplicado, textoDuplicado);
        String mensaje = "Ya existe una pregunta activa coincidente por " + campo;
        return new PreguntaConflictoException(new ConflictoPreguntaDTO(
                "PREGUNTA_DUPLICADA_ACTIVA",
                campo,
                mensaje,
                null));
    }

    // Indica el campo coincidente sin incluir candidatos ni acciones de restauración.
    private PreguntaConflictoException crearConflictoEliminada(
            boolean nombreDuplicado,
            boolean textoDuplicado) {
        String campo = campoCoincidencia(nombreDuplicado, textoDuplicado);
        String mensaje =
                "Ya existe una pregunta eliminada coincidente por " + campo
                        + "; no se permite restaurarla desde esta operación";
        return new PreguntaConflictoException(new ConflictoPreguntaDTO(
                "PREGUNTA_DUPLICADA_ELIMINADA",
                campo,
                mensaje,
                null));
    }

    private PreguntaConflictoException crearConflictoRestauracion(
            List<Pregunta> eliminadasPorNombre,
            List<Pregunta> eliminadasPorTexto) {
        Map<Integer, Pregunta> candidatasPorCodigo = new TreeMap<>();
        for (Pregunta candidata : eliminadasPorNombre) {
            candidatasPorCodigo.put(candidata.getCodigo(), candidata);
        }
        for (Pregunta candidata : eliminadasPorTexto) {
            candidatasPorCodigo.put(candidata.getCodigo(), candidata);
        }

        List<Integer> codigos = new ArrayList<>(candidatasPorCodigo.keySet());
        Map<Integer, List<PonderacionItem>> ponderacionesPorPregunta = new HashMap<>();
        for (PonderacionItem ponderacion :
                ponderacionItemDAO.findByPreguntaCodigoIn(codigos)) {
            ponderacionesPorPregunta
                    .computeIfAbsent(
                            ponderacion.getPregunta().getCodigo(),
                            codigo -> new ArrayList<>())
                    .add(ponderacion);
        }

        List<CandidatoRestauracionPreguntaDTO> candidatas =
                candidatasPorCodigo.values().stream()
                        .map(candidata -> crearCandidatoRestauracion(
                                candidata,
                                ponderacionesPorPregunta.getOrDefault(
                                        candidata.getCodigo(),
                                        List.of())))
                        .toList();
        String campo = campoCoincidencia(
                !eliminadasPorNombre.isEmpty(),
                !eliminadasPorTexto.isEmpty());
        String mensaje =
                "La coincidencia corresponde a una pregunta eliminada y requiere restauración";
        PreguntaEliminadaRestaurableDTO restauracion =
                new PreguntaEliminadaRestaurableDTO(candidatas, campo, mensaje);

        return new PreguntaConflictoException(new ConflictoPreguntaDTO(
                "PREGUNTA_REQUIERE_RESTAURACION",
                campo,
                mensaje,
                restauracion));
    }

    private CandidatoRestauracionPreguntaDTO crearCandidatoRestauracion(
            Pregunta candidata,
            List<PonderacionItem> ponderaciones) {
        List<PonderacionItemResponseDTO> ponderacionesDTO = ponderaciones.stream()
                .map(ponderacion -> {
                    ItemOpcion item = ponderacion.getItemOpcion();
                    return new PonderacionItemResponseDTO(
                            item.getIdItemOpcion(),
                            item.getDescripcion(),
                            item.getOrdenVisualizacion(),
                            ponderacion.getPonderacion());
                })
                .sorted(Comparator.comparing(
                        PonderacionItemResponseDTO::ordenVisualizacion))
                .toList();

        return new CandidatoRestauracionPreguntaDTO(
                candidata.getCodigo(),
                candidata.getFactor().getCompetencia().getCodigo(),
                candidata.getFactor().getCodigo(),
                candidata.getNombre(),
                candidata.getPregunta(),
                candidata.getDescripcion(),
                candidata.getOpcionRespuesta().getIdOpcionRespuesta(),
                candidata.getOpcionRespuesta().getNombre(),
                ponderacionesDTO);
    }

    private String campoCoincidencia(boolean nombre, boolean texto) {
        if (nombre && texto) {
            return "NOMBRE_Y_TEXTO";
        }
        return nombre ? "NOMBRE" : "TEXTO";
    }

    private String obtenerNombreRestriccion(Throwable excepcion) {
        Throwable actual = excepcion;
        while (actual != null) {
            if (actual instanceof ConstraintViolationException violacion) {
                return violacion.getConstraintName();
            }
            actual = actual.getCause();
        }
        return null;
    }

    //CU33 generar pregunta con IA
    @Transactional(readOnly = true)
    public CrearPreguntaRequest generarPreguntaIA(PreguntaIAEntradaDTO dto){
        //Validamos las entradas
        if (dto == null) {
            throw new IllegalArgumentException("Debe completar todos los datos obligatorios para generar la pregunta");
        }
        if(dto.getCodigoCompetencia() == null){
                throw new IllegalArgumentException("Debe indicar una competencia");
        }
        if(dto.getCodigoFactor() == null){
                throw new IllegalArgumentException("Debe indicar un factor");
        }
        if(dto.getIdOpcionRespuesta() == null){
                throw new IllegalArgumentException("Debe indicar una opción de respuesta");
        }

        //Buscamos lo que necesitamos mandar al generarPreguntaIA
        Competencia competencia = competenciaDAO.findById(dto.getCodigoCompetencia()).get();
        Factor factor = factorDAO.findById(dto.getCodigoFactor()).get();
        OpcionRespuesta opcionRespuesta = opcionRespuestaDAO.findById(dto.getIdOpcionRespuesta()).get();

        return asistenteIA.generarPreguntaIA(competencia, factor, dto.getDescripcion(), opcionRespuesta);

    }



    @Transactional
    public String eliminarPreguntaLogicamente(PreguntaDTO preguntaAEliminar, Authentication autor) 
    {
        if (preguntaAEliminar == null) 
            throw new IllegalArgumentException("Debe indicar la pregunta a eliminar");

        if(preguntaAEliminar.getCompetencia() == null || preguntaAEliminar.getCompetencia().isBlank())
                throw new IllegalArgumentException("Debe indicar la competencia de la pregunta a eliminar");

        if(preguntaAEliminar.getFactor() == null || preguntaAEliminar.getFactor().isBlank())
                throw new IllegalArgumentException("Debe indicar el factor de la pregunta a eliminar");

        if(preguntaAEliminar.getPregunta() == null || preguntaAEliminar.getPregunta().isBlank())
                throw new IllegalArgumentException("Debe indicar la pregunta a eliminar");

        if(autor == null || autor.getName() == null || autor.getName().isBlank())
                throw new IllegalArgumentException("Debe estar autenticado para eliminar una pregunta");

        List<Pregunta> preguntas = preguntaDAO.buscarPreguntas(
                preguntaAEliminar.getCompetencia().trim().toLowerCase(Locale.ROOT),
                preguntaAEliminar.getFactor().trim().toLowerCase(Locale.ROOT),
                preguntaAEliminar.getPregunta().trim().toLowerCase(Locale.ROOT));

        if(preguntas.isEmpty())
            throw new IllegalArgumentException("No se encontró la pregunta a eliminar");
        
        if(preguntas.size() > 1)
            throw new IllegalArgumentException("No se admiten preguntas duplicadas, por favor verifique la pregunta a eliminar");

        Pregunta pregunta = preguntas.get(0); 

        pregunta.setEliminado(true);
        preguntaDAO.saveAndFlush(pregunta);

        RegistroEliminacion registroAuditoria = new RegistroEliminacion();

        LocalDateTime ahora = LocalDateTime.now();
        registroAuditoria.setFecha(ahora.toLocalDate());
        registroAuditoria.setHora(ahora.toLocalTime());
        registroAuditoria.setNombreUsuario(autor.getName());
        registroAuditoria.setTipoEntidadEliminada("Pregunta");
        registroAuditoria.setNombreEntidadEliminada(pregunta.getNombre());

        registroEliminacionDao.saveAndFlush(registroAuditoria);

        return pregunta.getNombre();
    }
}
