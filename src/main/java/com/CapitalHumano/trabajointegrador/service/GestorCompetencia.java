package com.CapitalHumano.trabajointegrador.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.dto.CompetenciaDetallesDTO;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GestorCompetencia {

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
}