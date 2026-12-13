package com.CapitalHumano.trabajointegrador.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.CapitalHumano.trabajointegrador.dto.CrearFactorRequest;
import com.CapitalHumano.trabajointegrador.dto.FactorGestionDTO;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.FactorDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GestorFactor {

    private final FactorDAO factorDAO;
    private final CompetenciaDAO competenciaDAO;

    @Transactional(readOnly = true)
    public List<Integer> obtenerOrdenesDisponibles(Integer codigoCompetencia) {
        validarCompetenciaActiva(codigoCompetencia);
        // Obtener todos los factores de la competencia y sus números de orden
        List<Factor> factores =
                factorDAO.findByCompetenciaCodigoOrderByNroOrdenAsc(codigoCompetencia);

        // Crear un conjunto de números de orden ocupados
        Set<Integer> ordenesOcupados = factores.stream()
                .map(Factor::getNroOrden)
                .collect(Collectors.toSet());

        // Encontrar el número de orden máximo
        int maximoOrden = factores.stream()
                .mapToInt(Factor::getNroOrden)
                .max()
                .orElse(0);

        // Generar una lista de números de orden disponibles
        return IntStream.rangeClosed(1, maximoOrden + 1)
                .filter(orden -> !ordenesOcupados.contains(orden))
                .boxed()
                .toList();
    }

    @Transactional
    public FactorGestionDTO crearFactor(CrearFactorRequest solicitud) {

        // Validar que la competencia exista y esté activa
        Competencia competencia = competenciaDAO
                .buscarActivaPorCodigoParaActualizar(solicitud.codigoCompetencia())
                .orElseThrow(() -> new IllegalArgumentException(
                        "La competencia indicada no existe o está inactiva."));

        if (factorDAO.existsById(solicitud.codigo())) {
            throw new IllegalStateException(
                    "Ya existe un factor con el código " + solicitud.codigo() + ".");
        }
        if (factorDAO.existeActivoPorNombreNormalizado(solicitud.nombre())) {
            throw new IllegalStateException(
                    "Ya existe un factor con el nombre " + solicitud.nombre() + ".");
        }
        if (factorDAO.existsByCompetenciaCodigoAndNroOrden(
                solicitud.codigoCompetencia(), solicitud.nroOrden())) {
            throw new IllegalStateException(
                    "El número de orden ya está ocupado en la competencia seleccionada.");
        }

        Factor factor = Factor.builder()
                .codigo(solicitud.codigo())
                .nombre(solicitud.nombre())
                .descripcion(solicitud.descripcion())
                .nroOrden(solicitud.nroOrden())
                .competencia(competencia)
                .eliminado(false)
                .build();

        return aDTO(factorDAO.save(factor));
    }

    public List<FactorGestionDTO> buscarFactores(String competencia, String factor) {
        String filtroCompetencia = normalizarFiltro(competencia);
        String filtroFactor = normalizarFiltro(factor);
        if (filtroCompetencia == null && filtroFactor == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar al menos un criterio de búsqueda.");
        }

        return factorDAO.buscarFactores(filtroCompetencia, filtroFactor).stream()
                .map(this::aDTO)
                .toList();
    }

    private Competencia validarCompetenciaActiva(Integer codigoCompetencia) {
        return competenciaDAO.findById(codigoCompetencia)
                .filter(competencia -> !Boolean.TRUE.equals(competencia.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "La competencia indicada no existe o está inactiva."));
    }

    private String normalizarFiltro(String valor) {
        return valor == null || valor.isBlank()
                ? null
                : "%" + valor.trim().toLowerCase(Locale.ROOT) + "%";
    }

    private FactorGestionDTO aDTO(Factor factor) {
        return new FactorGestionDTO(
                factor.getCodigo(),
                factor.getNombre(),
                factor.getDescripcion(),
                factor.getNroOrden(),
                factor.getCompetencia().getCodigo(),
                factor.getCompetencia().getNombre());
    }
}
