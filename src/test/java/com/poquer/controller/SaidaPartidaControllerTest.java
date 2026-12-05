package com.poquer.controller;

import com.poquer.dto.response.SaidaPartidaResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.GlobalExceptionHandler;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.model.StatusPartida;
import com.poquer.service.ApuracaoRodadaService;
import com.poquer.service.JogadorService;
import com.poquer.service.PartidaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SaidaPartidaControllerTest {

    @Mock
    private PartidaService partidaService;

    @Mock
    private JogadorService jogadorService;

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
    void deveRetornar200EDelegarSaidaAoService() throws Exception {
        when(partidaService.sair(10L, 2L)).thenReturn(new SaidaPartidaResponse(
                true, "Jogador saiu da partida com sucesso.", 10L, 2L, StatusPartida.ABERTA, 1));

        mvc.perform(post("/poker/10/sair").param("idJogador", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.idPartida").value(10))
                .andExpect(jsonPath("$.idJogador").value(2))
                .andExpect(jsonPath("$.statusPartida").value("ABERTA"))
                .andExpect(jsonPath("$.numeroJogadoresPresentes").value(1));

        verify(partidaService).sair(10L, 2L);
        verifyNoMoreInteractions(partidaService);
        verifyNoInteractions(jogadorService, apuracaoRodadaService);
    }

    @Test
    void deveRetornar400QuandoIdJogadorNaoForInformadoOuInvalido() throws Exception {
        mvc.perform(post("/poker/10/sair"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mvc.perform(post("/poker/10/sair").param("idJogador", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(partidaService);
    }

    @Test
    void deveRetornar404QuandoPartidaOuJogadorNaoExistir() throws Exception {
        when(partidaService.sair(99L, 2L))
                .thenThrow(new RecursoNaoEncontradoException("Partida com id 99 não foi encontrada."));

        mvc.perform(post("/poker/99/sair").param("idJogador", "2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Partida com id 99 não foi encontrada."));
    }

    @Test
    void deveRetornar400QuandoRegraDeEstadoImpedirSaida() throws Exception {
        when(partidaService.sair(10L, 2L))
                .thenThrow(new BusinessException("Não é possível sair de uma partida em andamento."));

        mvc.perform(post("/poker/10/sair").param("idJogador", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Não é possível sair de uma partida em andamento."));
    }
}
