package com.CapitalHumano.trabajointegrador.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.CapitalHumano.trabajointegrador.entity.Puesto;

@Repository
public interface PuestoDAO extends JpaRepository<Puesto, String> {

    List<Puesto> findAll();

    List<Puesto> findByEliminadoFalse();

    Optional<Puesto> findByEliminadoFalseAndNombrePuestoIgnoreCase(String nombrePuesto);

    @Query(value = """
            SELECT p.codigo_puesto AS "codigoPuesto",
                   p.nombre_puesto AS "nombrePuesto",
                   p.empresa AS empresa,
                   COUNT(DISTINCT c.nro_candidato) AS candidatos,
                   COUNT(c.clave) FILTER (WHERE c.estado_id = 3)
                       AS "evaluacionesCompletas"
            FROM puesto p
            LEFT JOIN evaluacion e
                ON e.codigo_puesto = p.codigo_puesto
            LEFT JOIN cuestionario c
                ON c.id_evaluacion = e.id
            WHERE p.eliminado = false
              AND (:codigo IS NULL OR LOWER(p.codigo_puesto)
                   LIKE LOWER(CONCAT('%', :codigo, '%')))
              AND (:nombre IS NULL OR LOWER(p.nombre_puesto)
                   LIKE LOWER(CONCAT('%', :nombre, '%')))
              AND (:empresa IS NULL OR LOWER(p.empresa)
                   LIKE LOWER(CONCAT('%', :empresa, '%')))
            GROUP BY p.codigo_puesto, p.nombre_puesto, p.empresa
            ORDER BY p.codigo_puesto
            """, nativeQuery = true)
    List<PuestoOrdenMeritoProjection> buscarPuestosOrdenMerito(
            @Param("codigo") String codigo,
            @Param("nombre") String nombre,
            @Param("empresa") String empresa);

    @Query("""
        SELECT p
        FROM Puesto p
        WHERE p.eliminado = false
        AND (CAST(:codigo AS string) IS NULL OR LOWER(p.codigoPuesto)
            LIKE LOWER(CONCAT('%', CAST(:codigo AS string), '%')))
        AND (CAST(:nombre AS string) IS NULL OR LOWER(p.nombrePuesto)
            LIKE LOWER(CONCAT('%', CAST(:nombre AS string), '%')))
        AND (CAST(:empresa AS string) IS NULL OR LOWER(p.empresa)
            LIKE LOWER(CONCAT('%', CAST(:empresa AS string), '%')))
    """)
    public List<Puesto> buscarPuestos (
        @Param("codigo") String codigo,
        @Param("nombre") String nombre,
        @Param("empresa") String empresa
    );
}