package com.CapitalHumano.trabajointegrador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.CapitalHumano.trabajointegrador.entity.Candidato;
import com.CapitalHumano.trabajointegrador.entity.Cuestionario;
import com.CapitalHumano.trabajointegrador.repository.CandidatoDAO;
import com.CapitalHumano.trabajointegrador.repository.CuestionarioDAO;
import com.CapitalHumano.trabajointegrador.security.CandidatoPrincipal;

@ExtendWith(MockitoExtension.class)
class CandidatoAuthServiceTest {

    @Mock
    private CandidatoDAO candidatoDAO;

    @Mock
    private CuestionarioDAO cuestionarioDAO;

    @InjectMocks
    private CandidatoAuthService candidatoAuthService;

    @Test
    void autenticaCandidatoConDatosYClaveValidos() {
        Candidato candidato = Candidato.builder()
                .nroCandidato(99002601)
                .tipoDocumento("DNI")
                .nroDocumento(99002601)
                .eliminado(false)
                .build();
        Cuestionario cuestionario = Cuestionario.builder()
                .clave("T0260001")
                .candidato(candidato)
                .build();

        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 99002601)).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoOEnProceso(99002601))
                .thenReturn(Optional.of(cuestionario));

        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar(" dni ", 99002601, "T0260001");

        assertThat(principal).contains(
                new CandidatoPrincipal(99002601, "T0260001"));
    }

    @Test
    void autenticaCandidatoConTipoDocumentoLE() {
        Candidato candidato = Candidato.builder()
                .nroCandidato(99002602)
                .tipoDocumento("LE")
                .nroDocumento(12345678)
                .eliminado(false)
                .build();
        Cuestionario cuestionario = Cuestionario.builder()
                .clave("ABCDEFGH")
                .candidato(candidato)
                .build();
        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "LE", 12345678)).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoOEnProceso(99002602))
                .thenReturn(Optional.of(cuestionario));

        Optional<CandidatoPrincipal> principal =
                candidatoAuthService.autenticar("LE", 12345678, "ABCDEFGH");

        assertThat(principal).contains(
                new CandidatoPrincipal(99002602, "ABCDEFGH"));
        verify(candidatoDAO).findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "LE", 12345678);
    }

    @Test
    void rechazaCandidatoInexistente() {
        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 12345678)).thenReturn(null);

        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar("DNI", 12345678, "T0260001");

        assertThat(principal).isEmpty();
        verify(candidatoDAO).findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 12345678);
        verifyNoInteractions(cuestionarioDAO);
    }

    @Test
    void rechazaClaveQueNoPerteneceAlCuestionario() {
        Candidato candidato = Candidato.builder()
                .nroCandidato(99002601)
                .tipoDocumento("DNI")
                .nroDocumento(99002601)
                .eliminado(false)
                .build();
        Cuestionario cuestionario = Cuestionario.builder()
                .clave("OTRAKEY")
                .candidato(candidato)
                .build();

        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 99002601)).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoOEnProceso(99002601))
                .thenReturn(Optional.of(cuestionario));

        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar("DNI", 99002601, "T0260001");

        assertThat(principal).isEmpty();
    }

    @Test
    void rechazaCandidatoSinCuestionarioActivo() {
        Candidato candidato = Candidato.builder()
                .nroCandidato(99002601)
                .tipoDocumento("DNI")
                .nroDocumento(99002601)
                .eliminado(false)
                .build();

        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 99002601)).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoOEnProceso(99002601))
                .thenReturn(Optional.empty());

        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar("DNI", 99002601, "T0260001");

        assertThat(principal).isEmpty();
    }

    @Test
    void rechazaCandidatoEliminadoPorqueElDaoFiltraEliminadoFalse() {
        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 99002601)).thenReturn(null);

        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar("DNI", 99002601, "T0260001");

        assertThat(principal).isEmpty();
        verify(candidatoDAO).findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 99002601);
        verifyNoInteractions(cuestionarioDAO);
    }

    @Test
    void rechazaCuestionarioCompletoIncompletoOSinContestar() {
        Candidato candidato = Candidato.builder()
                .nroCandidato(99002601)
                .tipoDocumento("DNI")
                .nroDocumento(99002601)
                .eliminado(false)
                .build();

        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 99002601)).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoOEnProceso(99002601))
                .thenReturn(Optional.empty());

        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar("DNI", 99002601, "T0260001");

        assertThat(principal).isEmpty();
    }

    @Test
    void rechazaClaveConDiferenciaDeMayusculas() {
        Candidato candidato = Candidato.builder()
                .nroCandidato(99002601)
                .tipoDocumento("DNI")
                .nroDocumento(99002601)
                .eliminado(false)
                .build();
        Cuestionario cuestionario = Cuestionario.builder()
                .clave("T0260001")
                .candidato(candidato)
                .build();

        when(candidatoDAO.findBytipoDocumentoAndNroDocumentoAndEliminadoFalse(
                "DNI", 99002601)).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoOEnProceso(99002601))
                .thenReturn(Optional.of(cuestionario));

        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar("DNI", 99002601, "t0260001");

        assertThat(principal).isEmpty();
    }

    @Test
    void rechazaDatosVaciosSinConsultarRepositorios() {
        Optional<CandidatoPrincipal> principal = candidatoAuthService
                .autenticar(" ", null, "");

        assertThat(principal).isEmpty();
        verifyNoInteractions(candidatoDAO, cuestionarioDAO);
    }

    @Test
    void toStringDelPrincipalNoIncluyeLaClave() {
        CandidatoPrincipal principal =
                new CandidatoPrincipal(99002601, "T0260001");

        assertThat(principal.toString())
                .isEqualTo("CandidatoPrincipal{idCandidato=99002601}");
        assertThat(principal.toString()).doesNotContain("T0260001");
    }
}
