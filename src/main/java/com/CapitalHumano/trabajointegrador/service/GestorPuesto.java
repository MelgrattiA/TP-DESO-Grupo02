package com.CapitalHumano.trabajointegrador.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.CapitalHumano.trabajointegrador.dto.CaracteristicaPuestoDTO;
import com.CapitalHumano.trabajointegrador.dto.CompetenciaDTO;
import com.CapitalHumano.trabajointegrador.dto.PuestoDTO;
import com.CapitalHumano.trabajointegrador.entity.CaracteristicaPuesto;
import com.CapitalHumano.trabajointegrador.entity.CaracteristicaPuestoId;
import com.CapitalHumano.trabajointegrador.entity.Competencia;
import com.CapitalHumano.trabajointegrador.entity.Puesto;
import com.CapitalHumano.trabajointegrador.repository.CaracteristicaPuestoDAO;
import com.CapitalHumano.trabajointegrador.repository.CompetenciaDAO;
import com.CapitalHumano.trabajointegrador.repository.PuestoDAO;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class GestorPuesto {
    private final PuestoDAO puestoDAO;
    private final CompetenciaDAO competenciaDAO;
    private final CaracteristicaPuestoDAO caracteristicaPuestoDAO;
    
    //Funcion para buscar los puestos si tiene algun fitro 
    public List<PuestoDTO> buscarPuestos(String codigo, String nombre, String empresa){
        //Normalizamos los argumentos de entrada
        String codigoFiltro = normalizarFiltro(codigo);
        String nombreFiltro = normalizarFiltro(nombre);
        String empresaFiltro = normalizarFiltro(empresa);

        //Si no se ingreso ningún argumento tira la excepción
        if (codigoFiltro == null && nombreFiltro == null && empresaFiltro == null) {
            throw new IllegalArgumentException("Debe ingresar al menos un criterio de búsqueda");
        }

        //Buscamos los puestos según los argumentos filtrados
        List<Puesto> puestos = puestoDAO.buscarPuestos(codigoFiltro, nombreFiltro, empresaFiltro);

        List<PuestoDTO> puestoDTOs = new ArrayList<PuestoDTO>();

        //Construimos la lista de DTOs
        for(Puesto p: puestos){
            puestoDTOs.add(obtenPuestoDTO(p));
        }

        return puestoDTOs;
    }

    //Función para normalizar los filtros de busqueda
    private String normalizarFiltro(String filtro) {
        return filtro == null || filtro.isBlank() ? null : filtro.trim();
    }

    //Función para construir el DTO
    private PuestoDTO obtenPuestoDTO(Puesto puesto){
        return PuestoDTO.builder()
            .codigo(puesto.getCodigoPuesto())
            .nombre(puesto.getNombrePuesto())
            .empresa(puesto.getEmpresa())
        .build();
    }

    //Funcion para obtener todas las competencias activas y devolverlas en una lista de DTOs de competencias
    public List<CompetenciaDTO> obtenerCompetencias () {
        //Obtenemos todas las competencias
        List<Competencia> competencias = competenciaDAO.findByEliminadoFalseOrderByCodigoAsc();

        List<CompetenciaDTO> competenciaDTOs = new ArrayList<CompetenciaDTO>();

        //Construimos los DTOs
        for(Competencia c: competencias){
            competenciaDTOs.add(obtenerCompetenciaDTO(c));
        }

        return competenciaDTOs;
    }

    private CompetenciaDTO obtenerCompetenciaDTO (Competencia competencia){
        return CompetenciaDTO.builder()
            .codigo(competencia.getCodigo())
            .nombre(competencia.getNombre())
        .build();
    }

    //Función para crear el puesto con sus caracteristicas
    @Transactional 
    public void crearPuesto (String codigo, String nombre, String descripcion, String empresa, List<CaracteristicaPuestoDTO> caracteristicaPuestoDTOs){
        //Normalizamos los argumentos de entrada
        String codigoFiltro = normalizarFiltro(codigo);
        String nombreFiltro = normalizarFiltro(nombre);
        String empresaFiltro = normalizarFiltro(empresa);
        String descripcionFiltro = normalizarFiltro(descripcion);

        //Validamos los datos ingresados
        validarCamposFaltantes(codigoFiltro, nombreFiltro, descripcionFiltro, empresaFiltro, caracteristicaPuestoDTOs);
        validarPonderaciones(caracteristicaPuestoDTOs);
        validarCodigoYNombre(codigoFiltro.toUpperCase(), nombreFiltro);

        //Creamos el puesto y lo guardamos
        
        Puesto puesto = Puesto.builder()
            .codigoPuesto(codigoFiltro.toUpperCase())
            .nombrePuesto(nombreFiltro)
            .descripcion(descripcionFiltro)
            .empresa(empresaFiltro)
            .eliminado(false)
        .build();

        puestoDAO.save(puesto);

        //Creamos cada caracteristica del puesto
        for (CaracteristicaPuestoDTO dto: caracteristicaPuestoDTOs){
            //Obtenemos la competencia
            Optional<Competencia> competencia = competenciaDAO.findById(dto.getCodigo());

            //Creamos y guardamos la caracteristica del puesto
            CaracteristicaPuesto cp = CaracteristicaPuesto.builder()
                .id(new CaracteristicaPuestoId())
                .puesto(puesto)
                .competencia(competencia.get())
                .ponderacionMinima(dto.getPonderacion())
            .build();

            caracteristicaPuestoDAO.save(cp);
        }

    }

    //Función que valida los campos faltantes para crear pregunta
    private void validarCamposFaltantes(String codigo, String nombre, String descripcion, String empresa, List<CaracteristicaPuestoDTO> caracteristicaPuestoDTOs){
        Map<String, Boolean> filtro = new LinkedHashMap<String, Boolean>();
        //Agregamos el string con el nombre del campo y un booleano que indica su presencia
        filtro.put("Código", codigo == null);
        filtro.put("Nombre del Puesto", nombre == null);
        filtro.put("Descripción", descripcion == null);
        filtro.put("Empresa", empresa == null);
        filtro.put("Características del Puesto", caracteristicaPuestoDTOs == null || caracteristicaPuestoDTOs.isEmpty());

        //Agregamos el string de error con los campos que le falten datos
        String faltantes = filtro.entrySet().stream()
            .filter(Map.Entry::getValue)
            .map(Map.Entry::getKey)
        .collect(Collectors.joining(", "));

        //Si faltan datos tiramos la excepcion
        if(!faltantes.isEmpty()){
            throw new IllegalArgumentException("Faltan ingresar datos en los campos: " + faltantes);
        }

    }

    //función para validar que las ponderaciones de caracrteristicas del puesto esten entre 0 y 10
    private void validarPonderaciones (List<CaracteristicaPuestoDTO> caracteristicaPuestoDTOs){
        //Creamos un lista de las competencias invalidas
        List<String> invalidas = caracteristicaPuestoDTOs.stream()
            .filter(dto -> !ponderacionValida(dto.getPonderacion()))
            .map(dto -> dto.getCodigo().toString())
        .toList();

        //Si hay ponderaciones invalidas tiramos una excepción señalando los códigos de las competencias invalidas
        if(!invalidas.isEmpty()){
            throw new IllegalArgumentException("La ponderación debe estar entre 0 y 10 de las competencias: " + String.join(", ", invalidas));
        }
    }

    //función para validar que la ponderación este entre 0 y 10
    private boolean ponderacionValida (BigDecimal ponderacion){
        return ponderacion != null
            && ponderacion.compareTo(BigDecimal.ZERO) >= 0
            && ponderacion.compareTo(BigDecimal.TEN) <=0;

    }

    //función para validar que ni el código ni el nombre esten en uso
    private void validarCodigoYNombre(String codigo, String nombre){
        String invalidos = null;

        if(existeCodigo(codigo)){
            invalidos = "código";
        }

        if(existeNombre(nombre)){
            if(invalidos == null){
                invalidos = "nombre";
            }
            else {
                invalidos = invalidos + " y nombre";
            }
        }

        //Si alguno o ambos están en uso tira la excepción
        if(!(invalidos == null)){
            throw new IllegalArgumentException("El " + invalidos + " ya esta en uso, por favor use otro");
        }
    }

    //Funcion para ver si existe codigo del puesto
    private boolean existeCodigo(String codigo){
        Optional<Puesto> resultado = puestoDAO.findById(codigo);

        return resultado.isPresent();
    }

    //Funcion para ver si existe nombre del puesto en los puestos activos
    private boolean existeNombre(String nombre){
        Optional<Puesto> resultado = puestoDAO.findByEliminadoFalseAndNombrePuestoIgnoreCase(nombre);

        return resultado.isPresent();
    }
}
