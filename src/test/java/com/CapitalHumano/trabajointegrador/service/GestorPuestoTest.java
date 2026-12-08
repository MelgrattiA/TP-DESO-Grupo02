package com.CapitalHumano.trabajointegrador.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.entity.Puesto;
import com.CapitalHumano.trabajointegrador.repository.PuestoDAO;

@ExtendWith(MockitoExtension.class)
public class GestorPuestoTest {

    @InjectMocks
    private GestorPuesto gestorPuesto;

    //mockeamos el dao
    @Mock 
    private PuestoDAO puestoDAO;

    @Test
    public void buscarPuestosSinArgumentos(){
        assertThrows(IllegalArgumentException.class, () -> {gestorPuesto.buscarPuestos(null, null, null);});
        assertThrows(IllegalArgumentException.class, () -> {gestorPuesto.buscarPuestos("", "", "");});
        assertThrows(IllegalArgumentException.class, () -> {gestorPuesto.buscarPuestos(" ", null, "    ");});
        assertThrows(IllegalArgumentException.class, () -> {gestorPuesto.buscarPuestos("  ", "        ", "    ");});
    }

    
    @Test
    public void buscarPuestosConCodigo(){
        Puesto puesto1 = new Puesto("AA1", "puesto1", "Descripcion", "empresa", false);
        Puesto puesto2 = new Puesto("AA2", "puesto2", "Descripcion", "empresa", false);
        List<Puesto> puestos = new ArrayList<Puesto>(List.of(puesto1, puesto2));

        //puestos para comparar con la salida
        PuestoDTO puestoDTO1 = new PuestoDTO("puesto1", "empresa", "AA1");
        PuestoDTO puestoDTO2 = new PuestoDTO("puesto2", "empresa", "AA2");
        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>(List.of(puestoDTO1, puestoDTO2));
       
    
        when(puestoDAO.buscarPuestos("A", null, null)).thenReturn(puestos);

        List<PuestoDTO> resultado = gestorPuesto.buscarPuestos("A", null, null);

        verify(puestoDAO).buscarPuestos("A", null, null);

        assertNotNull(resultado);
        assertEquals(puestoDTOs, resultado);
    }

    @Test
    public void buscarPuestosConNombre(){
        Puesto puesto1 = new Puesto("AA1", "puestoDesarrollo", "Descripcion", "empresa", false);
        List<Puesto> puestos = new ArrayList<Puesto>(List.of(puesto1));

        //puestos para comparar con la salida
        PuestoDTO puestoDTO1 = new PuestoDTO("puestoDesarrollo", "empresa", "AA1");
        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>(List.of(puestoDTO1));
       

        when(puestoDAO.buscarPuestos(null, "puestoD", null)).thenReturn(puestos);

        List<PuestoDTO> resultado = gestorPuesto.buscarPuestos(null, "puestoD", null);

        verify(puestoDAO).buscarPuestos(null, "puestoD", null);

        assertNotNull(resultado);
        assertEquals(puestoDTOs, resultado);
    }

    @Test
    public void buscarPuestosConEmpresa(){
        Puesto puesto1 = new Puesto("AA1", "puesto1", "Descripcion", "empresa1", false);
        Puesto puesto2 = new Puesto("AA2", "puesto2", "Descripcion", "empresa2", false);
        Puesto puesto3 = new Puesto("AA3", "puesto3", "Descripcion", "empresa3", false);
        List<Puesto> puestos = new ArrayList<Puesto>(List.of(puesto1, puesto2, puesto3));

        //puestos para comparar con la salida
        PuestoDTO puestoDTO1 = new PuestoDTO("puesto1", "empresa1", "AA1");
        PuestoDTO puestoDTO2 = new PuestoDTO("puesto2", "empresa2", "AA2");
        PuestoDTO puestoDTO3 = new PuestoDTO("puesto3", "empresa3", "AA3");
        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>(List.of(puestoDTO1, puestoDTO2, puestoDTO3));
       

        when(puestoDAO.buscarPuestos(null, null, "empresa")).thenReturn(puestos);

        List<PuestoDTO> resultado = gestorPuesto.buscarPuestos(null, null, "empresa");

        verify(puestoDAO).buscarPuestos(null, null, "empresa");

        assertNotNull(resultado);
        assertEquals(puestoDTOs, resultado);
    }

    @Test
    public void buscarPuestosConCodigoYNombre(){
        Puesto puesto1 = new Puesto("AA1", "puesto1", "Descripcion", "empresa", false);
        List<Puesto> puestos = new ArrayList<Puesto>(List.of(puesto1));

        //puestos para comparar con la salida
        PuestoDTO puestoDTO1 = new PuestoDTO("puesto1", "empresa", "AA1");
        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>(List.of(puestoDTO1));
       

        when(puestoDAO.buscarPuestos("A", "puesto", null)).thenReturn(puestos);

        List<PuestoDTO> resultado = gestorPuesto.buscarPuestos("A", "puesto", null);

        verify(puestoDAO).buscarPuestos("A", "puesto", null);

        assertNotNull(resultado);
        assertEquals(puestoDTOs, resultado);
    }

    @Test
    public void buscarPuestosConCodigoNombreYEmpresa(){
        Puesto puesto1 = new Puesto("AA1", "puesto1", "Descripcion", "empresa1", false);
        Puesto puesto2 = new Puesto("AA2", "puesto2", "Descripcion", "empresa2", false);
        Puesto puesto3 = new Puesto("AA3", "puesto3", "Descripcion", "empresa3", false);
        List<Puesto> puestos = new ArrayList<Puesto>(List.of(puesto1, puesto2, puesto3));

        //puestos para comparar con la salida
        PuestoDTO puestoDTO1 = new PuestoDTO("puesto1", "empresa1", "AA1");
        PuestoDTO puestoDTO2 = new PuestoDTO("puesto2", "empresa2", "AA2");
        PuestoDTO puestoDTO3 = new PuestoDTO("puesto3", "empresa3", "AA3");
        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>(List.of(puestoDTO1, puestoDTO2, puestoDTO3));
       

        when(puestoDAO.buscarPuestos("A", "puesto", "empresa")).thenReturn(puestos);

        List<PuestoDTO> resultado = gestorPuesto.buscarPuestos("A", "puesto", "empresa");

        verify(puestoDAO).buscarPuestos("A", "puesto", "empresa");

        assertNotNull(resultado);
        assertEquals(puestoDTOs, resultado);
    }

    @Test
    public void normalizaFiltrosAntesDeConsultar() {
        when(puestoDAO.buscarPuestos("A", "puesto", "empresa"))
            .thenReturn(List.of());

        gestorPuesto.buscarPuestos("  A  ", " puesto ", " empresa ");

        verify(puestoDAO).buscarPuestos("A", "puesto", "empresa");
    }

    @Test
    public void buscarPuestosConFiltrosVaciosNoLlamaAlDAO() {
        assertThrows(IllegalArgumentException.class,() -> gestorPuesto.buscarPuestos("  ", "  ", "  "));

        verifyNoInteractions(puestoDAO);
    }

    @Test
    public void devuelveListaVaciaCuandoNoHayCoincidencias() {
        when(puestoDAO.buscarPuestos("ZZZ", null, null)).thenReturn(List.of());

        List<PuestoDTO> resultado = gestorPuesto.buscarPuestos("ZZZ", null, null);

        verify(puestoDAO).buscarPuestos("ZZZ", null, null);
        assertEquals(List.of(), resultado);
        assertNotNull(resultado);
    }

}
