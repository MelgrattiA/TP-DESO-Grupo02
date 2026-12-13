package com.CapitalHumano.trabajointegrador.service;

import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.CapitalHumano.trabajointegrador.dto.EstadisticasInformeDTO;
import com.CapitalHumano.trabajointegrador.entity.Candidato;
import com.CapitalHumano.trabajointegrador.repository.CandidatoDAO;

import lombok.RequiredArgsConstructor;

/**
 * CU 006: Importar candidatos desde un archivo CSV.
 *
 * El archivo se valida completo antes de guardar nada y el guardado ocurre en
 * una única transacción: o se importan todas las filas o no se importa ninguna.
 */
@Service
@RequiredArgsConstructor
public class GestorImportacionCandidatos {

    private static final char SEPARADOR = ';';
    private static final int MAX_ERRORES_INFORMADOS = 20;
    private static final Set<String> TIPOS_DOCUMENTO = Set.of("DNI", "LE", "LC", "PP");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    // Nombres de columnas esperados (ya normalizados: minúsculas y sin tildes).
    private static final String COL_NRO_CANDIDATO = "nro candidato";
    private static final String COL_APELLIDO = "apellido";
    private static final String COL_NOMBRE = "nombre";
    private static final String COL_NRO_DOCUMENTO = "nro documento";
    private static final String COL_TIPO_DOCUMENTO = "tipo documento";
    private static final String COL_FECHA_NACIMIENTO = "fecha de nacimiento";
    private static final String COL_GENERO = "genero";
    private static final String COL_NACIONALIDAD = "nacionalidad";
    private static final String COL_EMAIL = "email";
    private static final String COL_ESCOLARIDAD = "escolaridad";
    private static final String COL_ELIMINADO = "eliminado";

    private static final List<String> COLUMNAS = List.of(
            COL_NRO_CANDIDATO, COL_APELLIDO, COL_NOMBRE, COL_NRO_DOCUMENTO,
            COL_TIPO_DOCUMENTO, COL_FECHA_NACIMIENTO, COL_GENERO,
            COL_NACIONALIDAD, COL_EMAIL, COL_ESCOLARIDAD, COL_ELIMINADO);

    private final CandidatoDAO candidatoDAO;

    /**
     * Importa los candidatos del archivo: crea los nuevos, actualiza los que
     * ya existen por número de candidato y marca como eliminados los que así
     * lo indica el archivo.
     *
     * @param archivo CSV separado por punto y coma con encabezado en la primera fila
     * @return cantidad de candidatos creados, actualizados y eliminados
     * @throws IllegalArgumentException si el archivo es inválido (no se guarda nada)
     */
    @Transactional
    public EstadisticasInformeDTO importarInforme(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un archivo CSV con contenido.");
        }

        List<Candidato> filas = leerArchivoCSV(archivo);
        if (filas.isEmpty()) {
            throw new IllegalArgumentException("El archivo no contiene candidatos para importar.");
        }

        List<Integer> numeros = filas.stream().map(Candidato::getNroCandidato).toList();
        Map<Integer, Candidato> existentes = new HashMap<>();
        candidatoDAO.findAllById(numeros).forEach(c -> existentes.put(c.getNroCandidato(), c));

        int creados = 0;
        int actualizados = 0;
        int eliminados = 0;
        List<Candidato> aGuardar = new ArrayList<>(filas.size());

        for (Candidato datos : filas) {
            Candidato destino = existentes.get(datos.getNroCandidato());
            boolean esNuevo = destino == null;
            if (esNuevo) {
                destino = new Candidato();
                destino.setNroCandidato(datos.getNroCandidato());
            }
            copiarDatos(datos, destino);
            aGuardar.add(destino);

            if (Boolean.TRUE.equals(datos.getEliminado())) {
                eliminados++;
            } else if (esNuevo) {
                creados++;
            } else {
                actualizados++;
            }
        }

        candidatoDAO.saveAll(aGuardar);
        return new EstadisticasInformeDTO(creados, actualizados, eliminados);
    }

    private void copiarDatos(Candidato origen, Candidato destino) {
        destino.setApellido(origen.getApellido());
        destino.setNombre(origen.getNombre());
        destino.setTipoDocumento(origen.getTipoDocumento());
        destino.setNroDocumento(origen.getNroDocumento());
        destino.setFechaNacimiento(origen.getFechaNacimiento());
        destino.setGenero(origen.getGenero());
        destino.setNacionalidad(origen.getNacionalidad());
        destino.setEmail(origen.getEmail());
        destino.setEscolaridad(origen.getEscolaridad());
        destino.setEliminado(origen.getEliminado());
    }

    // ---------------------------------------------------------------- lectura

    /** Lee y valida todas las filas; si hay errores informa los primeros y no devuelve nada. */
    private List<Candidato> leerArchivoCSV(MultipartFile archivo) {
        String contenido = decodificar(archivo);

        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setDelimiter(SEPARADOR)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .get();

        List<Candidato> candidatos = new ArrayList<>();
        List<String> errores = new ArrayList<>();
        Set<Integer> numerosVistos = new HashSet<>();

        try (CSVParser parser = formato.parse(new StringReader(contenido))) {
            Map<String, Integer> indices = null;

            for (CSVRecord fila : parser) {
                if (indices == null) {
                    indices = leerEncabezado(fila);
                    continue;
                }

                long linea = fila.getRecordNumber();
                List<String> erroresFila = new ArrayList<>();
                Candidato candidato = convertirFila(fila, indices, erroresFila);

                if (candidato != null && !numerosVistos.add(candidato.getNroCandidato())) {
                    erroresFila.add("el Nro candidato " + candidato.getNroCandidato()
                            + " está repetido en el archivo");
                }
                if (erroresFila.isEmpty()) {
                    candidatos.add(candidato);
                } else {
                    errores.add("Línea " + linea + ": " + String.join("; ", erroresFila));
                }
            }

            if (indices == null) {
                throw new IllegalArgumentException("El archivo está vacío.");
            }
        } catch (IOException | IllegalStateException e) {
            throw new IllegalArgumentException(
                    "No se pudo leer el archivo CSV: " + e.getMessage());
        }

        if (!errores.isEmpty()) {
            List<String> visibles = errores.stream().limit(MAX_ERRORES_INFORMADOS).toList();
            String resto = errores.size() > MAX_ERRORES_INFORMADOS
                    ? "\n... y " + (errores.size() - MAX_ERRORES_INFORMADOS) + " errores más."
                    : "";
            throw new IllegalArgumentException(
                    "El archivo tiene errores y no se importó ningún candidato:\n"
                            + String.join("\n", visibles) + resto);
        }
        return candidatos;
    }

    /** Decodifica como UTF-8 y, si el archivo no lo es (p. ej. Excel), como ISO-8859-1. */
    private String decodificar(MultipartFile archivo) {
        byte[] bytes;
        try {
            bytes = archivo.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer el archivo recibido.");
        }

        String texto;
        try {
            texto = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            texto = new String(bytes, StandardCharsets.ISO_8859_1);
        }
        // Elimina la marca BOM que agrega Excel al guardar en UTF-8.
        return texto.startsWith("\uFEFF") ? texto.substring(1) : texto;
    }

    private Map<String, Integer> leerEncabezado(CSVRecord encabezado) {
        Map<String, Integer> indices = new LinkedHashMap<>();
        for (int i = 0; i < encabezado.size(); i++) {
            indices.putIfAbsent(normalizar(encabezado.get(i)), i);
        }

        List<String> faltantes = COLUMNAS.stream()
                .filter(c -> !indices.containsKey(c))
                .toList();
        if (!faltantes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Faltan columnas en el encabezado: " + String.join(", ", faltantes)
                            + ". Verifique que el separador sea punto y coma (;).");
        }
        return indices;
    }

    // ------------------------------------------------------------ conversión

    private Candidato convertirFila(
            CSVRecord fila, Map<String, Integer> indices, List<String> errores) {
        Integer nroCandidato = entero(valor(fila, indices, COL_NRO_CANDIDATO), "Nro candidato", errores);
        String apellido = obligatorio(valor(fila, indices, COL_APELLIDO), "Apellido", errores);
        String nombre = obligatorio(valor(fila, indices, COL_NOMBRE), "Nombre", errores);
        Integer nroDocumento = entero(valor(fila, indices, COL_NRO_DOCUMENTO), "Nro documento", errores);
        String tipoDocumento = tipoDocumento(valor(fila, indices, COL_TIPO_DOCUMENTO), errores);
        LocalDate fechaNacimiento = fecha(valor(fila, indices, COL_FECHA_NACIMIENTO), errores);
        String genero = genero(valor(fila, indices, COL_GENERO), errores);
        String email = email(valor(fila, indices, COL_EMAIL), errores);
        Boolean eliminado = booleano(valor(fila, indices, COL_ELIMINADO), errores);

        if (!errores.isEmpty()) {
            return null;
        }
        return Candidato.builder()
                .nroCandidato(nroCandidato)
                .apellido(apellido)
                .nombre(nombre)
                .nroDocumento(nroDocumento)
                .tipoDocumento(tipoDocumento)
                .fechaNacimiento(fechaNacimiento)
                .genero(genero)
                .nacionalidad(vacioANulo(valor(fila, indices, COL_NACIONALIDAD)))
                .email(email)
                .escolaridad(vacioANulo(valor(fila, indices, COL_ESCOLARIDAD)))
                .eliminado(eliminado)
                .build();
    }

    private String valor(CSVRecord fila, Map<String, Integer> indices, String columna) {
        int indice = indices.get(columna);
        return indice < fila.size() ? fila.get(indice) : "";
    }

    private String obligatorio(String valor, String campo, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add(campo + " es obligatorio");
            return null;
        }
        return valor.trim();
    }

    private Integer entero(String valor, String campo, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add(campo + " es obligatorio");
            return null;
        }
        try {
            int numero = Integer.parseInt(valor.trim());
            if (numero < 0) {
                errores.add(campo + " no puede ser negativo");
                return null;
            }
            return numero;
        } catch (NumberFormatException e) {
            errores.add(campo + " debe ser numérico (valor: '" + valor + "')");
            return null;
        }
    }

    private String tipoDocumento(String valor, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add("Tipo documento es obligatorio");
            return null;
        }
        String tipo = valor.trim().toUpperCase(Locale.ROOT);
        if (!TIPOS_DOCUMENTO.contains(tipo)) {
            errores.add("Tipo documento inválido '" + valor + "' (permitidos: DNI, LE, LC, PP)");
            return null;
        }
        return tipo;
    }

    private LocalDate fecha(String valor, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add("Fecha de nacimiento es obligatoria");
            return null;
        }
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            errores.add("Fecha de nacimiento inválida '" + valor + "' (formato aaaa-mm-dd)");
            return null;
        }
    }

    private String genero(String valor, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add("Género es obligatorio");
            return null;
        }
        String genero = valor.trim().toUpperCase(Locale.ROOT);
        if (!genero.equals("H") && !genero.equals("M")) {
            errores.add("Género inválido '" + valor + "' (permitidos: H, M)");
            return null;
        }
        return genero;
    }

    private String email(String valor, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        if (!EMAIL.matcher(valor.trim()).matches()) {
            errores.add("Email inválido '" + valor + "'");
            return null;
        }
        return valor.trim();
    }

    private Boolean booleano(String valor, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            return Boolean.FALSE;
        }
        String v = valor.trim().toLowerCase(Locale.ROOT);
        if (v.equals("true")) {
            return Boolean.TRUE;
        }
        if (v.equals("false")) {
            return Boolean.FALSE;
        }
        errores.add("Eliminado inválido '" + valor + "' (permitidos: True, False)");
        return null;
    }

    private String vacioANulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /** Minúsculas, sin tildes y sin espacios extra, para comparar encabezados. */
    private String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
