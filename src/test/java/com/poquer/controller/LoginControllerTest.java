package com.poquer.controller;

import com.poquer.dto.request.LoginRequest;
import com.poquer.dto.response.LoginResponse;
import com.poquer.exception.CredenciaisInvalidasException;
import com.poquer.exception.GlobalExceptionHandler;
import com.poquer.service.ApuracaoRodadaService;
import com.poquer.service.JogadorService;
import com.poquer.service.PartidaService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    @Mock
    private JogadorService jogadorService;

    @Mock
    private PartidaService partidaService;

    @Mock
    private ApuracaoRodadaService apuracaoRodadaService;

    private MockMvc mvc;

    @BeforeEach
    void prepararController() {
        mvc = MockMvcBuilders.standaloneSetup(new PokerController(
                jogadorService, partidaService, apuracaoRodadaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deveRetornar200AoAutenticarJogador() throws Exception {
        LoginRequest request = new LoginRequest("ana@example.com", "senha123");
        when(jogadorService.login(request)).thenReturn(new LoginResponse(
                true, "Login realizado com sucesso.", 1L, "Ana", "ana@example.com", BigDecimal.valueOf(1000.00)));

        mvc.perform(post("/poker/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@example.com\",\"senha\":\"senha123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.idJogador").value(1))
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.saldo").value(1000.0));

        verify(jogadorService).login(request);
        verifyNoMoreInteractions(jogadorService);
        verifyNoInteractions(partidaService, apuracaoRodadaService);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"email\":\" \",\"senha\":\"senha123\"}",
            "{\"email\":\"invalido\",\"senha\":\"senha123\"}",
            "{\"email\":\"ana@example.com\",\"senha\":\" \"}",
            "{",
            ""
    })
    void deveRetornar400ParaRequisicaoInvalidaAntesDeChamarService(String json) throws Exception {
        mvc.perform(post("/poker/login").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(jogadorService);
    }

    @Test
    void deveRetornar401QuandoCredenciaisForemInvalidas() throws Exception {
        when(jogadorService.login(any(LoginRequest.class)))
                .thenThrow(new CredenciaisInvalidasException("E-mail ou senha inválidos."));

        mvc.perform(post("/poker/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@example.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));
    }
}
