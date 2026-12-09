package com.CapitalHumano.trabajointegrador.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CaracteristicaPuestoDTO {
    private Integer codigo;
    private BigDecimal ponderacion;
}
