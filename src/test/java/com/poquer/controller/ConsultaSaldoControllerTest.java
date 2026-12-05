package com.poquer.controller;

import com.poquer.dto.response.ConsultaSaldoResponse;
import com.poquer.exception.GlobalExceptionHandler;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.service.ApuracaoRodadaService;
import com.poquer.service.JogadorService;
import com.poquer.service.PartidaService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ConsultaSaldoControllerTest {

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
    void deveRetornarSaldoConsultadoPelaFachada() throws Exception {
        when(jogadorService.consultarSaldo(1L))
                .thenReturn(new ConsultaSaldoResponse(1L, "Ana", new BigDecimal("1250.50")));

        mvc.perform(get("/poker/jogadores/1/saldo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idJogador").value(1))
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.saldo").value(1250.50));

        verify(jogadorService).consultarSaldo(1L);
        verifyNoInteractions(partidaService, apuracaoRodadaService);
    }

    @Test
    void deveRetornar404QuandoJogadorNaoExistir() throws Exception {
        when(jogadorService.consultarSaldo(99L))
                .thenThrow(new RecursoNaoEncontradoException("Jogador com id 99 não foi encontrado."));

        mvc.perform(get("/poker/jogadores/99/saldo"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(jogadorService).consultarSaldo(99L);
        verifyNoInteractions(partidaService, apuracaoRodadaService);
    }
}
