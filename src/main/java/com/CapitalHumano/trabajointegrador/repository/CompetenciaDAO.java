package com.CapitalHumano.trabajointegrador.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.CapitalHumano.trabajointegrador.entity.Competencia;

@Repository
public interface CompetenciaDAO extends JpaRepository<Competencia, Integer> {

    List<Competencia> findByEliminadoFalseOrderByCodigoAsc();

    // CU12 - Gestion de Competencias - Buscar competencias
    @Query("""

            SELECT c FROM Competencia c
            WHERE c.eliminado = false
            AND (:codigo IS NULL OR c.codigo = :codigo)
            AND (:nombre IS NULL OR lower(c.nombre) LIKE :nombre)
            ORDER BY c.codigo ASC
            """)

    List<Competencia> buscarCompetencias(
            @Param("codigo") Integer codigo,
            @Param("nombre") String nombre);

    // CU13 - Validar que no exista una competencia activa con el mismo nombre
    @Query("""
            SELECT COUNT(c) > 0
            FROM Competencia c
            WHERE c.eliminado = false
              AND upper(function('btrim', c.nombre)) = :nombreNormalizado
            """)
    boolean existeActivaPorNombreNormalizado(
            @Param("nombreNormalizado") String nombreNormalizado);
}
