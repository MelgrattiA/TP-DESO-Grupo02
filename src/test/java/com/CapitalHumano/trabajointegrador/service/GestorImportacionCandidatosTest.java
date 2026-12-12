package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.CapitalHumano.trabajointegrador.dto.EstadisticasInformeDTO;
import com.CapitalHumano.trabajointegrador.entity.Candidato;
import com.CapitalHumano.trabajointegrador.repository.CandidatoDAO;

@ExtendWith(MockitoExtension.class)
class GestorImportacionCandidatosTest {

    private static final String ENCABEZADO =
            "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;"
            + "Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado\n";

    @Mock
    private CandidatoDAO candidatoDAO;

    @InjectMocks
    private GestorImportacionCandidatos gestorImportacionCandidatos;

    @Test
    void creaActualizaYEliminaSegunElArchivo() {
        Candidato existente = Candidato.builder()
                .nroCandidato(2)
                .apellido("Viejo")
                .eliminado(false)
                .build();
        when(candidatoDAO.findAllById(any())).thenReturn(List.of(existente));

        EstadisticasInformeDTO resultado = gestorImportacionCandidatos.importarInforme(csv(
                "1;Perez;Ana;30111222;DNI;1990-05-20;M;Argentina;ana@mail.com;Universitario;False\n"
                + "2;Gomez;Luis;28111222;LE;1985-01-10;H;Chilena;;Secundario;False\n"
                + "3;Sosa;Eva;27111222;PP;1980-12-01;M;;;;True\n"));

        assertThat(resultado.getCandidatosCreados()).isEqualTo(1);
        assertThat(resultado.getCandidatosActualizados()).isEqualTo(1);
        assertThat(resultado.getCandidatosEliminados()).isEqualTo(1);
        assertThat(existente.getApellido()).isEqualTo("Gomez");
        assertThat(existente.getFechaNacimiento()).isEqualTo(LocalDate.of(1985, 1, 10));
        verify(candidatoDAO).saveAll(any());
    }

    @Test
    void conErroresInformaLasLineasYNoGuardaNada() {
        assertThatThrownBy(() -> gestorImportacionCandidatos.importarInforme(csv(
                "1;Perez;Ana;30111222;XX;1990-05-20;M;;;;False\n"
                + "2;Gomez;Luis;abc;DNI;20/01/1985;Z;;;;quizas\n")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Línea 2")
                .hasMessageContaining("Línea 3");

        verify(candidatoDAO, never()).saveAll(any());
    }

    @Test
    void rechazaNumeroDeCandidatoRepetidoEnElArchivo() {
        assertThatThrownBy(() -> gestorImportacionCandidatos.importarInforme(csv(
                "1;A;B;1;DNI;1990-01-01;M;;;;False\n"
                + "1;C;D;2;DNI;1990-01-01;H;;;;False\n")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("repetido");

        verify(candidatoDAO, never()).saveAll(any());
    }

    @Test
    void rechazaArchivoSinTodasLasColumnas() {
        MockMultipartFile sinColumnas = new MockMultipartFile("archivo", "c.csv",
                "text/csv", "Nro candidato;Apellido\n1;A\n".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> gestorImportacionCandidatos.importarInforme(sinColumnas))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Faltan columnas");
    }

    private MockMultipartFile csv(String filas) {
        return new MockMultipartFile("archivo", "candidatos.csv", "text/csv",
                (ENCABEZADO + filas).getBytes(StandardCharsets.UTF_8));
    }
}
