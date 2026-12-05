package com.CapitalHumano.trabajointegrador.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.CapitalHumano.trabajointegrador.entity.Cuestionario;

@Repository
public interface CuestionarioDAO extends JpaRepository<Cuestionario, String> {

        // Busca todos los cuestionarios asociados a un puesto específico, incluyendo la información del candidato y el estado del cuestionario.
    @Query("""
            SELECT DISTINCT c
            FROM Cuestionario c
            JOIN FETCH c.candidato
            JOIN FETCH c.estado
            WHERE c.evaluacion.puesto.codigoPuesto = :codigoPuesto
            """)
    List<Cuestionario> buscarTodosPorCodigoPuesto(
            @Param("codigoPuesto") String codigoPuesto);

    @Query("""
            SELECT c
            FROM Cuestionario c
            WHERE c.candidato.nroCandidato = :nroCandidato
              AND c.estado.idEstadoCuestionario IN (1, 2)
            """)
    Optional<Cuestionario> buscarActivoOEnProceso(
            @Param("nroCandidato") Integer nroCandidato);
            
    @Query("""
        SELECT c.candidato.nroCandidato
        FROM Cuestionario c
        WHERE c.candidato.nroCandidato IN :listaID
        AND (c.estado.nombre) IN ('Activo', 'En Proceso')
    """)
    List <Integer> buscarActivosOenProceso(
        @Param ("listaID") List <Integer> listaIdCandidatos
    );


        @Query("""
                SELECT c
                FROM Cuestionario c
                WHERE c.evaluacion.puesto.codigoPuesto = :codigoPuesto
                AND c.evaluacion.numeroEvaluacion IN :numeroEvaluaciones
        """)
    List<Cuestionario> buscarPorCodigoPuestoYNumeroEvaluaciones(String codigoPuesto, List<Long> numeroEvaluaciones);
}
