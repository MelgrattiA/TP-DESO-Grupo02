package com.CapitalHumano.trabajointegrador.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.dto.FactorGestionDTO;
import com.CapitalHumano.trabajointegrador.entity.Factor;
import com.CapitalHumano.trabajointegrador.repository.FactorDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GestorFactor {

    private final FactorDAO factorDAO;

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
