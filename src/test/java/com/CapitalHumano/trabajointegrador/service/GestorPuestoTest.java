package com.CapitalHumano.trabajointegrador.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.entity.Puesto;
import com.CapitalHumano.trabajointegrador.repository.PuestoDAO;

@SpringBootTest 
@ExtendWith(MockitoExtension.class)
public class GestorPuestoTest {

    @Autowired 
    @InjectMocks
    private GestorPuesto gestorPuesto;

    @Mock 
    private PuestoDAO puestoDAO;

    @Test
    public void buscarPuestosSinArgumentos(){
        assertThrows(IllegalArgumentException.class, () -> {gestorPuesto.buscarPuestos(null, null, null);});
        assertThrows(IllegalArgumentException.class, () -> {gestorPuesto.buscarPuestos("", "", "");});
        assertThrows(IllegalArgumentException.class, () -> {gestorPuesto.buscarPuestos(" ", null, "    ");});
    }

    //REVISAR
    @Test
    public void buscarPuestosConCodigo(){
        Puesto puesto1 = new Puesto("AA1", "puesto1", "Descripcion", "empresa", false);
        Puesto puesto2 = new Puesto("AA2", "puesto2", "Descripcion", "empresa", false);
        List<Puesto> puestos = new ArrayList<Puesto>(List.of(puesto1, puesto2));

        PuestoDTO puestoDTO1 = new PuestoDTO("puesto1", "empresa", "AA1");
        PuestoDTO puestoDTO2 = new PuestoDTO("puesto2", "empresa", "AA2");
        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>(List.of(puestoDTO1, puestoDTO2));
       
    

        when(puestoDAO.buscarPuestos("A", null, null)).thenReturn(puestos);

        List<PuestoDTO> resultado = gestorPuesto.buscarPuestos("A", null, null);

        assertNotNull(resultado);
        assertEquals(puestoDTOs, resultado);
    }

}
