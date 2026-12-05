package com.CapitalHumano.trabajointegrador.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.CapitalHumano.trabajointegrador.entity.Evaluacion;

public interface EvaluacionDAO extends JpaRepository <Evaluacion, Long> {

    @Query("""
        SELECT COUNT (e.id)
        FROM Evaluacion e
        WHERE e.puesto.codigoPuesto = :codigo_puesto
    """)
    long cantidadEvaluacionesPuesto(@Param("codigo_puesto") String codigo_puesto);
        
    public List<Evaluacion> findByPuestoCodigoPuesto(String codigoPuesto);   
}
    