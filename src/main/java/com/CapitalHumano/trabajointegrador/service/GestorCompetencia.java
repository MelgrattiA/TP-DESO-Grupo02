package com.CapitalHumano.trabajointegrador.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.CapitalHumano.trabajointegrador.dto.CompetenciaDetallesDTO;
import com.CapitalHumano.trabajointegrador.dto.CrearCompetenciaRequest;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GestorCompetencia {

    private static final Locale LOCALE_ES_AR = Locale.forLanguageTag("es-AR");

    private final CompetenciaDAO competenciaDAO;

    public List<CompetenciaDetallesDTO> buscarCompetencias(Integer codigo, String nombre) {
        if (codigo != null && codigo <= 0) {
            throw new IllegalArgumentException("El código de competencia debe ser mayor a cero.");
        }

        String nombreFiltro = (nombre == null || nombre.isBlank())
                ? null
                : "%" + nombre.trim().toLowerCase() + "%";

        return competenciaDAO.buscarCompetencias(codigo, nombreFiltro).stream()
                .map(competencia -> new CompetenciaDetallesDTO(
                        competencia.getCodigo(),
                        competencia.getNombre(),
                        competencia.getDescripcion()))
                .toList();
    }

    @Transactional
    public CompetenciaDetallesDTO crearCompetencia(CrearCompetenciaRequest solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud de creación es obligatoria.");
        }
        if (solicitud.codigo() == null || solicitud.codigo() <= 0) {
            throw new IllegalArgumentException("El código de competencia debe ser mayor a cero.");
        }
        if (solicitud.nombre() == null || solicitud.nombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la competencia es obligatorio.");
        }

        if (competenciaDAO.existsById(solicitud.codigo())) {
            throw new IllegalStateException(
                    "Ya existe una competencia con el código " + solicitud.codigo() + ".");
        }

        String nombreNormalizado = solicitud.nombre().toUpperCase(LOCALE_ES_AR);
        if (competenciaDAO.existeActivaPorNombreNormalizado(nombreNormalizado)) {
            throw new IllegalStateException(
                    "Ya existe una competencia activa con el nombre indicado.");
        }

        Competencia nueva = Competencia.builder()
                .codigo(solicitud.codigo())
                .nombre(solicitud.nombre())
                .descripcion(solicitud.descripcion())
                .eliminado(false)
                .build();

        Competencia guardada = competenciaDAO.saveAndFlush(nueva);

        return new CompetenciaDetallesDTO(
                guardada.getCodigo(),
                guardada.getNombre(),
                guardada.getDescripcion());
    }
}