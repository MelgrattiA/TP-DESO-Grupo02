package com.CapitalHumano.trabajointegrador.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "evaluacion",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_evaluacion_numero_puesto",
        columnNames = {"numero_evaluacion", "codigo_puesto"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evaluacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "numero_evaluacion", nullable = false)
    private Integer numeroEvaluacion;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "codigo_puesto", nullable = false)
    private Puesto puesto;
}
