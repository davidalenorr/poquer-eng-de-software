package com.poquer.controller;

import com.poquer.dto.request.LiquidacaoRodadaRequest;
import com.poquer.dto.response.ApuracaoRodadaResponse;
import com.poquer.dto.response.LiquidacaoRodadaResponse;
import com.poquer.dto.response.SaldoJogadorResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.GlobalExceptionHandler;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.service.LiquidacaoRodadaService;
import java.math.BigDecimal;
import java.util.List;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LiquidacaoRodadaControllerTest {

    private static final String JSON_VALIDO = """
            {
              "valorApostaPorJogador": 50.00,
              "cartasComunitarias": [
                {"valor":"AS","naipe":"ESPADAS"},
                {"valor":"REI","naipe":"ESPADAS"},
                {"valor":"DAMA","naipe":"ESPADAS"},
                {"valor":"VALETE","naipe":"ESPADAS"},
                {"valor":"DEZ","naipe":"ESPADAS"}
              ]
            }
            """;

    @Mock
    private LiquidacaoRodadaService liquidacaoRodadaService;

    private MockMvc mvc;

    @BeforeEach
    void prepararController() {
        mvc = MockMvcBuilders.standaloneSetup(new RodadaFinanceiroController(liquidacaoRodadaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deveRetornar200ComSaldosAtualizadosAposLiquidacao() throws Exception {
        ApuracaoRodadaResponse apuracao = new ApuracaoRodadaResponse(10L, false, List.of(1L), List.of());
        LiquidacaoRodadaResponse response = new LiquidacaoRodadaResponse(
                apuracao,
                new BigDecimal("50.00"),
                new BigDecimal("100.00"),
                List.of(
                        new SaldoJogadorResponse(1L, "Ana", new BigDecimal("1050.00"), true),
                        new SaldoJogadorResponse(2L, "Bia", new BigDecimal("950.00"), false)));
        when(liquidacaoRodadaService.liquidar(eq(10L), any(LiquidacaoRodadaRequest.class))).thenReturn(response);

        mvc.perform(post("/poker/10/liquidarRodada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.poteTotal").value(100.0))
                .andExpect(jsonPath("$.saldosAtualizados.length()").value(2))
                .andExpect(jsonPath("$.saldosAtualizados[0].saldoAtual").value(1050.0))
                .andExpect(jsonPath("$.saldosAtualizados[0].vencedor").value(true))
                .andExpect(jsonPath("$.saldosAtualizados[1].saldoAtual").value(950.0));

        verify(liquidacaoRodadaService).liquidar(eq(10L), any(LiquidacaoRodadaRequest.class));
        verifyNoMoreInteractions(liquidacaoRodadaService);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"valorApostaPorJogador\":0,\"cartasComunitarias\":[{\"valor\":\"AS\",\"naipe\":\"ESPADAS\"},{\"valor\":\"REI\",\"naipe\":\"ESPADAS\"},{\"valor\":\"DAMA\",\"naipe\":\"ESPADAS\"},{\"valor\":\"VALETE\",\"naipe\":\"ESPADAS\"},{\"valor\":\"DEZ\",\"naipe\":\"ESPADAS\"}]}",
            "{\"valorApostaPorJogador\":50.00,\"cartasComunitarias\":[]}",
            "{"
    })
    void deveRecusarCorpoInvalidoAntesDeChamarService(String json) throws Exception {
        mvc.perform(post("/poker/10/liquidarRodada").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(liquidacaoRodadaService);
    }

    @Test
    void deveRetornar404ParaPartidaInexistente() throws Exception {
        when(liquidacaoRodadaService.liquidar(eq(99L), any(LiquidacaoRodadaRequest.class)))
                .thenThrow(new RecursoNaoEncontradoException("Partida com id 99 não foi encontrada."));

        mvc.perform(post("/poker/99/liquidarRodada").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deveRetornar400ParaErroDeNegocio() throws Exception {
        when(liquidacaoRodadaService.liquidar(eq(10L), any(LiquidacaoRodadaRequest.class)))
                .thenThrow(new BusinessException("O jogador Bia não possui saldo suficiente para cobrir a aposta."));

        mvc.perform(post("/poker/10/liquidarRodada").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("O jogador Bia não possui saldo suficiente para cobrir a aposta."));
    }
}
