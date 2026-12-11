package com.CapitalHumano.trabajointegrador.dto;

import java.util.List;

import lombok.Data;

@Data
public class AltaPuestoDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private String empresa;
    private List<CaracteristicaPuestoDTO> caracteristicas;
}
