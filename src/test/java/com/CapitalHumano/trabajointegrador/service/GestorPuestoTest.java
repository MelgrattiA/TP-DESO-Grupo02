package com.CapitalHumano.trabajointegrador.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import com.CapitalHumano.trabajointegrador.dto.CaracteristicaPuestoDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaDTO;
import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.entity.CaracteristicaPuesto;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Puesto;
import com.CapitalHumano.trabajointegrador.repository.CaracteristicaPuestoDAO;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.PuestoDAO;

@ExtendWith(MockitoExtension.class)
public class GestorPuestoTest {

    @InjectMocks
    private GestorPuesto gestorPuesto;

    //mockeamos los DAOs
    @Mock 
    private PuestoDAO puestoDAO;
    @Mock
    private CompetenciaDAO competenciaDAO;
    @Mock
    private CaracteristicaPuestoDAO caracteristicaPuestoDAO;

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

    @Test
    public void seObtienenCompetencias(){
        Competencia competencia1 = new Competencia(123, "Competencia1", "Descripcion", false);
        Competencia competencia2 = new Competencia(456, "Competencia2", "Descripcion", false);
        List<Competencia> competencias = new ArrayList<Competencia>(List.of(competencia1, competencia2));

        //Competencias para comparar con la salida
        CompetenciaDTO competenciaDTO1 = new CompetenciaDTO(123, "Competencia1");
        CompetenciaDTO competenciaDTO2 = new CompetenciaDTO(456, "Competencia2");
        List<CompetenciaDTO> competenciaDTOs = new ArrayList<CompetenciaDTO>(List.of(competenciaDTO1, competenciaDTO2));

        when(competenciaDAO.findByEliminadoFalseOrderByCodigoAsc()).thenReturn(competencias);

        List<CompetenciaDTO> resultado = gestorPuesto.obtenerCompetencias();

        verify(competenciaDAO).findByEliminadoFalseOrderByCodigoAsc();

        assertNotNull(resultado);
        assertEquals(competenciaDTOs, resultado);        
    }

     @Test
    public void listaVaciaCuandoNoHayCompetenciasObtienenCompetencias(){
        List<Competencia> competencias = new ArrayList<Competencia>();
        //Competencias para comparar con la salida
        List<CompetenciaDTO> competenciaDTOs = new ArrayList<CompetenciaDTO>();

        when(competenciaDAO.findByEliminadoFalseOrderByCodigoAsc()).thenReturn(competencias);

        List<CompetenciaDTO> resultado = gestorPuesto.obtenerCompetencias();

        verify(competenciaDAO).findByEliminadoFalseOrderByCodigoAsc();

        assertNotNull(resultado);
        assertEquals(competenciaDTOs, resultado);        
    }

    @Test
    public void crearPuestoConDatosValidos(){
        Competencia competencia1 = new Competencia(123, "Competencia1", "Descripcion", false);
        Competencia competencia2 = new Competencia(456, "Competencia2", "Descripcion", false);
        CaracteristicaPuestoDTO caracteristica1 = new CaracteristicaPuestoDTO(123, BigDecimal.ZERO);
        CaracteristicaPuestoDTO caracteristica2 = new CaracteristicaPuestoDTO(456, BigDecimal.TEN);
        List<CaracteristicaPuestoDTO> caracteristicas = List.of(caracteristica1, caracteristica2);

        when(puestoDAO.findById("AA1")).thenReturn(Optional.empty());
        when(puestoDAO.findByEliminadoFalseAndNombrePuestoIgnoreCase("puesto1")).thenReturn(Optional.empty());
        when(competenciaDAO.findById(123)).thenReturn(Optional.of(competencia1));
        when(competenciaDAO.findById(456)).thenReturn(Optional.of(competencia2));

        gestorPuesto.crearPuesto("  aa1  ", " puesto1 ", " descripcion ", " empresa ", caracteristicas);

        ArgumentCaptor<Puesto> puestoCaptor = ArgumentCaptor.forClass(Puesto.class);
        verify(puestoDAO).save(puestoCaptor.capture());
        Puesto puestoGuardado = puestoCaptor.getValue();

        assertEquals("AA1", puestoGuardado.getCodigoPuesto());
        assertEquals("puesto1", puestoGuardado.getNombrePuesto());
        assertEquals("descripcion", puestoGuardado.getDescripcion());
        assertEquals("empresa", puestoGuardado.getEmpresa());
        assertEquals(false, puestoGuardado.getEliminado());

        verify(puestoDAO).findById("AA1");
        verify(puestoDAO).findByEliminadoFalseAndNombrePuestoIgnoreCase("puesto1");
        verify(competenciaDAO).findById(123);
        verify(competenciaDAO).findById(456);

        ArgumentCaptor<CaracteristicaPuesto> caracteristicaCaptor =
            ArgumentCaptor.forClass(CaracteristicaPuesto.class);
        verify(caracteristicaPuestoDAO, times(2)).save(caracteristicaCaptor.capture());
        List<CaracteristicaPuesto> caracteristicasGuardadas = caracteristicaCaptor.getAllValues();

        assertEquals(puestoGuardado, caracteristicasGuardadas.get(0).getPuesto());
        assertEquals(competencia1, caracteristicasGuardadas.get(0).getCompetencia());
        assertEquals(BigDecimal.ZERO, caracteristicasGuardadas.get(0).getPonderacionMinima());
        assertEquals(puestoGuardado, caracteristicasGuardadas.get(1).getPuesto());
        assertEquals(competencia2, caracteristicasGuardadas.get(1).getCompetencia());
        assertEquals(BigDecimal.TEN, caracteristicasGuardadas.get(1).getPonderacionMinima());
    }

    @Test
    public void crearPuestoSinDatosObligatorios(){
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto(" ", null, "", null, null));

        assertEquals(
            "Faltan ingresar datos en los campos: Código, Nombre del Puesto, Descripción, Empresa, Características del Puesto",
            excepcion.getMessage());
        verifyNoInteractions(puestoDAO, competenciaDAO, caracteristicaPuestoDAO);
    }

    @Test
    public void crearPuestoSinCaracteristicas(){
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto("AA1", "puesto1", "descripcion", "empresa", List.of()));

        assertEquals(
            "Faltan ingresar datos en los campos: Características del Puesto",
            excepcion.getMessage());
        verifyNoInteractions(puestoDAO, competenciaDAO, caracteristicaPuestoDAO);
    }

    @Test
    public void crearPuestoConPonderacionMenorQueCero(){
        CaracteristicaPuestoDTO caracteristica =
            new CaracteristicaPuestoDTO(123, new BigDecimal("-0.01"));

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto(
                "AA1",
                "puesto1",
                "descripcion",
                "empresa",
                List.of(caracteristica)));

        assertEquals(
            "La ponderación debe estar entre 0 y 10 de las competencias: 123",
            excepcion.getMessage());
        verifyNoInteractions(puestoDAO, competenciaDAO, caracteristicaPuestoDAO);
    }

    @Test
    public void crearPuestoConPonderacionMayorQueDiez(){
        CaracteristicaPuestoDTO caracteristica =
            new CaracteristicaPuestoDTO(456, new BigDecimal("10.01"));

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto(
                "AA1",
                "puesto1",
                "descripcion",
                "empresa",
                List.of(caracteristica)));

        assertEquals(
            "La ponderación debe estar entre 0 y 10 de las competencias: 456",
            excepcion.getMessage());
        verifyNoInteractions(puestoDAO, competenciaDAO, caracteristicaPuestoDAO);
    }

    @Test
    public void crearPuestoConPonderacionNula(){
        CaracteristicaPuestoDTO caracteristica =
            new CaracteristicaPuestoDTO(789, null);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto(
                "AA1",
                "puesto1",
                "descripcion",
                "empresa",
                List.of(caracteristica)));

        assertEquals(
            "La ponderación debe estar entre 0 y 10 de las competencias: 789",
            excepcion.getMessage());
        verifyNoInteractions(puestoDAO, competenciaDAO, caracteristicaPuestoDAO);
    }

    @Test
    public void crearPuestoConCodigoExistente(){
        Puesto puestoExistente = new Puesto(
            "AA1", "otro puesto", "Descripcion", "empresa", false);
        CaracteristicaPuestoDTO caracteristica =
            new CaracteristicaPuestoDTO(123, BigDecimal.ONE);

        when(puestoDAO.findById("AA1")).thenReturn(Optional.of(puestoExistente));

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto(
                "AA1",
                "puesto1",
                "descripcion",
                "empresa",
                List.of(caracteristica)));

        assertEquals(
            "El código ya esta en uso, por favor use otro",
            excepcion.getMessage());
        verify(puestoDAO).findById("AA1");
        verifyNoInteractions(competenciaDAO, caracteristicaPuestoDAO);
    }

    @Test
    public void crearPuestoConNombreExistente(){
        Puesto puestoExistente = new Puesto(
            "ZZ1", "puesto1", "Descripcion", "empresa", false);
        CaracteristicaPuestoDTO caracteristica =
            new CaracteristicaPuestoDTO(123, BigDecimal.ONE);

        when(puestoDAO.findById("AA1")).thenReturn(Optional.empty());
        when(puestoDAO.findByEliminadoFalseAndNombrePuestoIgnoreCase("puesto1"))
            .thenReturn(Optional.of(puestoExistente));

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto(
                "AA1",
                "puesto1",
                "descripcion",
                "empresa",
                List.of(caracteristica)));

        assertEquals(
            "El nombre ya esta en uso, por favor use otro",
            excepcion.getMessage());
        verify(puestoDAO).findById("AA1");
        verify(puestoDAO).findByEliminadoFalseAndNombrePuestoIgnoreCase("puesto1");
        verifyNoInteractions(competenciaDAO, caracteristicaPuestoDAO);
    }

    @Test
    public void crearPuestoConCodigoYNombreExistentes(){
        Puesto puestoPorCodigo = new Puesto(
            "AA1", "otro puesto", "Descripcion", "empresa", false);
        Puesto puestoPorNombre = new Puesto(
            "ZZ1", "puesto1", "Descripcion", "empresa", false);
        CaracteristicaPuestoDTO caracteristica =
            new CaracteristicaPuestoDTO(123, BigDecimal.ONE);

        when(puestoDAO.findById("AA1")).thenReturn(Optional.of(puestoPorCodigo));
        when(puestoDAO.findByEliminadoFalseAndNombrePuestoIgnoreCase("puesto1"))
            .thenReturn(Optional.of(puestoPorNombre));

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
            () -> gestorPuesto.crearPuesto(
                "AA1",
                "puesto1",
                "descripcion",
                "empresa",
                List.of(caracteristica)));

        assertEquals(
            "El código y nombre ya esta en uso, por favor use otro",
            excepcion.getMessage());
        verify(puestoDAO).findById("AA1");
        verify(puestoDAO).findByEliminadoFalseAndNombrePuestoIgnoreCase("puesto1");
        verifyNoInteractions(competenciaDAO, caracteristicaPuestoDAO);
    }

}
