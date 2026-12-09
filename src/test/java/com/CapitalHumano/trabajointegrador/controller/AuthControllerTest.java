package com.CapitalHumano.trabajointegrador.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.CapitalHumano.trabajointegrador.security.CandidatoPrincipal;
import com.CapitalHumano.trabajointegrador.service.CandidatoAuthService;
import com.CapitalHumano.trabajointegrador.config.SecurityConfig;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationManager consultorAuthenticationManager;

    @MockitoBean
    private CandidatoAuthService candidatoAuthService;

    @Test
    void loginConsultorValidoDevuelveRolConsultor() throws Exception {
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(
                "JPEREZ",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CONSULTOR")));
        when(consultorAuthenticationManager.authenticate(
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(auth);

        mockMvc.perform(post("/api/auth/login/consultor")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario":"jperez","password":"Clave123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CONSULTOR"))
                .andExpect(jsonPath("$.usuario").value("JPEREZ"));
    }

    @Test
    void passwordConsultorInvalidaDevuelve401ProblemDetail() throws Exception {
        when(consultorAuthenticationManager.authenticate(
                org.mockito.ArgumentMatchers.any()))
                .thenThrow(new BadCredentialsException("credenciales inválidas"));

        mockMvc.perform(post("/api/auth/login/consultor")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario":"JPEREZ","password":"incorrecta"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("El usuario o la contraseña no son válidos"));
    }

    @Test
    void ldapIndisponibleDevuelve503ProblemDetail() throws Exception {
        when(consultorAuthenticationManager.authenticate(
                org.mockito.ArgumentMatchers.any()))
                .thenThrow(new AuthenticationServiceException(
                        "LDAP no disponible"));

        mockMvc.perform(post("/api/auth/login/consultor")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario":"JPEREZ","password":"Clave123"}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "El servicio de autenticación no está disponible. Intente más tarde"));
    }

    @Test
    void loginCandidatoValidoGuardaRolSinExponerClave() throws Exception {
        CandidatoPrincipal principal =
                new CandidatoPrincipal(99002601, "T0260001");
        when(candidatoAuthService.autenticar(
                "DNI", 99002601, "T0260001"))
                .thenReturn(Optional.of(principal));

        mockMvc.perform(post("/api/auth/login/candidato")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipoDocumento":"DNI",
                                  "nroDocumento":99002601,
                                  "clave":"T0260001"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CANDIDATO"))
                .andExpect(jsonPath("$.usuario").value(99002601))
                .andExpect(jsonPath("$.clave").doesNotExist());
    }

    @Test
    void loginCandidatoAceptaTipoDocumentoLE() throws Exception {
        when(candidatoAuthService.autenticar(
                "LE", 12345678, "ABCDEFGH"))
                .thenReturn(Optional.of(
                        new CandidatoPrincipal(99002602, "ABCDEFGH")));

        mockMvc.perform(post("/api/auth/login/candidato")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipoDocumento":"LE",
                                  "nroDocumento":12345678,
                                  "clave":"ABCDEFGH"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CANDIDATO"))
                .andExpect(jsonPath("$.usuario").value(99002602))
                .andExpect(jsonPath("$.clave").doesNotExist());
    }

    @Test
    void loginCandidatoInvalidoDevuelve401ProblemDetail() throws Exception {
        when(candidatoAuthService.autenticar(
                "DNI", 99002601, "INCORRECTA"))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login/candidato")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipoDocumento":"DNI",
                                  "nroDocumento":99002601,
                                  "clave":"INCORRECTA"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato"));
    }

    @Test
    void meSinSesionDevuelve401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Debe iniciar sesión"));
    }

    @Test
    void csrfTokenEstaDisponibleAntesDeAutenticarse() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginSinTokenCsrfDevuelve403() throws Exception {
        mockMvc.perform(post("/api/auth/login/consultor"))
                .andExpect(status().isForbidden());
    }

    @Test
    void meConsultorDevuelveRolYUsuario() throws Exception {
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(
                "JPEREZ",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CONSULTOR")));

        mockMvc.perform(get("/api/auth/me")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CONSULTOR"))
                .andExpect(jsonPath("$.usuario").value("JPEREZ"));
    }

    @Test
    void meCandidatoNoIncluyeClave() throws Exception {
        CandidatoPrincipal principal =
                new CandidatoPrincipal(99002601, "T0260001");
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(
                principal,
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CANDIDATO")));

        mockMvc.perform(get("/api/auth/me")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CANDIDATO"))
                .andExpect(jsonPath("$.usuario").value(99002601))
                .andExpect(jsonPath("$.clave").doesNotExist())
                .andExpect(jsonPath("$.idCuestionario").doesNotExist());
    }

    @Test
    void logoutSinSesionDevuelve401ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/auth/logout").with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Debe iniciar sesión"));
    }

    @Test
    void logoutAutenticadoRespondeOkYBorraCookie() throws Exception {
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(
                "JPEREZ",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_CONSULTOR")));

        mockMvc.perform(post("/api/auth/logout")
                        .with(csrf())
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("JSESSIONID"))
                .andExpect(cookie().maxAge("JSESSIONID", 0))
                .andExpect(cookie().httpOnly("JSESSIONID", true))
                .andExpect(header().string(
                        "Set-Cookie",
                        org.hamcrest.Matchers.containsString("SameSite=Lax")));
    }
}
