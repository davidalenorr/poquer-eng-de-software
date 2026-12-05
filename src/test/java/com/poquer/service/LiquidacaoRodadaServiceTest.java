package com.poquer.service;

import com.poquer.dto.request.ApuracaoRodadaRequest;
import com.poquer.dto.request.CartaRequest;
import com.poquer.dto.request.LiquidacaoRodadaRequest;
import com.poquer.dto.response.ApuracaoRodadaResponse;
import com.poquer.dto.response.LiquidacaoRodadaResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.model.Jogador;
import com.poquer.model.Naipe;
import com.poquer.model.Partida;
import com.poquer.model.StatusPartida;
import com.poquer.model.ValorCarta;
import com.poquer.observer.AtualizacaoSaldoObserver;
import com.poquer.observer.PublicadorResultadoRodada;
import com.poquer.observer.RegistroLiquidacaoObserver;
import com.poquer.repository.JogadorRepository;
import com.poquer.repository.PartidaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidacaoRodadaServiceTest {

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private ApuracaoRodadaService apuracaoRodadaService;

    @Mock
    private JogadorRepository jogadorRepository;

    private RegistroLiquidacaoObserver registroObserver;
    private LiquidacaoRodadaService service;
    private Jogador ana;
    private Jogador bia;
    private Partida partida;
    private List<CartaRequest> mesa;

    @BeforeEach
    void prepararCenario() {
        AtualizacaoSaldoObserver saldoObserver = new AtualizacaoSaldoObserver(jogadorRepository);
        registroObserver = new RegistroLiquidacaoObserver();
        PublicadorResultadoRodada publicador = new PublicadorResultadoRodada(List.of(saldoObserver, registroObserver));
        service = new LiquidacaoRodadaService(partidaRepository, apuracaoRodadaService, publicador);

        ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        ana.setSaldo(new BigDecimal("1000.00"));
        bia = new Jogador("Bia", "bia@example.com", "senha123");
        bia.setId(2L);
        bia.setSaldo(new BigDecimal("1000.00"));

        partida = new Partida("Mesa Principal", 6, ana);
        partida.setId(10L);
        partida.getJogadores().add(bia);
        partida.setStatus(StatusPartida.EM_ANDAMENTO);

        mesa = List.of(
                new CartaRequest(ValorCarta.DOIS, Naipe.ESPADAS),
                new CartaRequest(ValorCarta.TRES, Naipe.COPAS),
                new CartaRequest(ValorCarta.SETE, Naipe.OUROS),
                new CartaRequest(ValorCarta.OITO, Naipe.PAUS),
                new CartaRequest(ValorCarta.NOVE, Naipe.ESPADAS));
    }

    @Test
    void deveApurarRodadaENotificarObserversParaAtualizarSaldosAutomaticamente() {
        ApuracaoRodadaResponse apuracao = new ApuracaoRodadaResponse(10L, false, List.of(1L), List.of());
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));
        when(apuracaoRodadaService.apurar(eq(10L), any(ApuracaoRodadaRequest.class))).thenReturn(apuracao);

        LiquidacaoRodadaResponse response = service.liquidar(10L, new LiquidacaoRodadaRequest(mesa, new BigDecimal("75.00")));

        assertEquals(new BigDecimal("75.00"), response.valorApostaPorJogador());
        assertEquals(new BigDecimal("150.00"), response.poteTotal());
        assertEquals(2, response.saldosAtualizados().size());
        assertEquals(new BigDecimal("1075.00"), response.saldosAtualizados().get(0).saldoAtual());
        assertTrue(response.saldosAtualizados().get(0).vencedor());
        assertEquals(new BigDecimal("925.00"), response.saldosAtualizados().get(1).saldoAtual());
        assertFalse(response.saldosAtualizados().get(1).vencedor());
        assertEquals(1, registroObserver.getEventosRegistrados().size());
        verify(jogadorRepository).saveAll(List.of(ana, bia));
    }

    @Test
    void deveRecusarQuandoPartidaNaoExistir() {
        when(partidaRepository.buscarPorIdComBloqueio(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.liquidar(99L, new LiquidacaoRodadaRequest(mesa, new BigDecimal("50.00"))));

        verifyNoInteractions(apuracaoRodadaService, jogadorRepository);
    }

    @Test
    void deveRecusarQuandoSaldoForInsuficienteAntesDeApurar() {
        bia.setSaldo(new BigDecimal("10.00"));
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));

        BusinessException erro = assertThrows(BusinessException.class,
                () -> service.liquidar(10L, new LiquidacaoRodadaRequest(mesa, new BigDecimal("50.00"))));

        assertEquals("O jogador Bia não possui saldo suficiente para cobrir a aposta.", erro.getMessage());
        verifyNoInteractions(apuracaoRodadaService, jogadorRepository);
        assertTrue(registroObserver.getEventosRegistrados().isEmpty());
    }

    @Test
    void deveRecusarQuandoRequisicaoOuApostaForInvalida() {
        assertThrows(BusinessException.class, () -> service.liquidar(10L, null));
        assertThrows(BusinessException.class, () -> service.liquidar(10L, new LiquidacaoRodadaRequest(mesa, null)));
        assertThrows(BusinessException.class,
                () -> service.liquidar(10L, new LiquidacaoRodadaRequest(mesa, BigDecimal.ZERO)));

        verifyNoInteractions(partidaRepository, apuracaoRodadaService, jogadorRepository);
    }
}
