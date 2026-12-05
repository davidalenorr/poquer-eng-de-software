package com.poquer.controller;

import com.poquer.dto.response.DealerResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.GlobalExceptionHandler;
import com.poquer.exception.RecursoNaoEncontradoException;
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
class DealerControllerTest {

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
    void deveRetornar200AoDefinirDealer() throws Exception {
        when(partidaService.definirDealer(10L)).thenReturn(new DealerResponse(
                true, "Dealer definido com sucesso.", 10L, 1L, "Ana", 0, 3));

        mvc.perform(post("/poker/10/dealer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.idPartida").value(10))
                .andExpect(jsonPath("$.idDealer").value(1))
                .andExpect(jsonPath("$.nomeDealer").value("Ana"))
                .andExpect(jsonPath("$.posicaoDealer").value(0))
                .andExpect(jsonPath("$.totalJogadores").value(3));

        verify(partidaService).definirDealer(10L);
        verifyNoMoreInteractions(partidaService);
        verifyNoInteractions(jogadorService, apuracaoRodadaService);
    }

    @Test
    void deveRetornar200AoMoverDealer() throws Exception {
        when(partidaService.moverDealer(10L)).thenReturn(new DealerResponse(
                true, "Posição do dealer movida com sucesso.", 10L, 2L, "Bia", 1, 3));

        mvc.perform(post("/poker/10/dealer/proximo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.idDealer").value(2))
                .andExpect(jsonPath("$.nomeDealer").value("Bia"))
                .andExpect(jsonPath("$.posicaoDealer").value(1));

        verify(partidaService).moverDealer(10L);
        verifyNoMoreInteractions(partidaService);
    }

    @Test
    void deveRetornar404QuandoPartidaNaoExistir() throws Exception {
        when(partidaService.definirDealer(99L))
                .thenThrow(new RecursoNaoEncontradoException("Partida com id 99 não foi encontrada."));

        mvc.perform(post("/poker/99/dealer"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deveRetornar400QuandoRegraDeNegocioImpedirMovimentacaoDoDealer() throws Exception {
        when(partidaService.moverDealer(10L))
                .thenThrow(new BusinessException("O dealer precisa ser definido antes de mover sua posição."));

        mvc.perform(post("/poker/10/dealer/proximo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("O dealer precisa ser definido antes de mover sua posição."));
    }
}
