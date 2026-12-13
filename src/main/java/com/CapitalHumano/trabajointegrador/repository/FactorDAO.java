package com.CapitalHumano.trabajointegrador.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.CapitalHumano.trabajointegrador.entity.Factor;

@Repository
public interface FactorDAO extends JpaRepository<Factor, Integer> {

    List<Factor> findByCompetenciaCodigoAndEliminadoFalseOrderByNroOrdenAsc(
            Integer codigoCompetencia);

    List<Factor> findByCompetenciaCodigoOrderByNroOrdenAsc(Integer codigoCompetencia);

    boolean existsByCompetenciaCodigoAndNroOrden(
            Integer codigoCompetencia,
            Integer nroOrden);

    @Query("""
            SELECT COUNT(f) > 0
            FROM Factor f
            WHERE f.eliminado = false
              AND upper(function('btrim', f.nombre)) = :nombreNormalizado
            """)
    boolean existeActivoPorNombreNormalizado(
            @Param("nombreNormalizado") String nombreNormalizado);

    @Query("""
            SELECT f
            FROM Factor f
            JOIN FETCH f.competencia c
            WHERE f.eliminado = false
              AND c.eliminado = false
              AND (:competencia IS NULL OR lower(c.nombre) LIKE :competencia)
              AND (:nombre IS NULL OR lower(f.nombre) LIKE :nombre)
            ORDER BY lower(f.nombre), f.codigo
            """)
    List<Factor> buscarFactores(
            @Param("competencia") String competencia,
            @Param("nombre") String nombre);
}
