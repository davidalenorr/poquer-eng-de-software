package com.poquer.service;

import com.poquer.dto.response.DealerResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.model.Jogador;
import com.poquer.model.Partida;
import com.poquer.model.StatusPartida;
import com.poquer.repository.CartasJogadorRepository;
import com.poquer.repository.PartidaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DealerServiceTest {

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private JogadorService jogadorService;

    @Mock
    private CartasJogadorRepository cartasJogadorRepository;

    @InjectMocks
    private PartidaService partidaService;

    private Jogador ana;
    private Jogador bia;
    private Jogador caio;
    private Partida partida;

    @BeforeEach
    void prepararPartida() {
        ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        bia = new Jogador("Bia", "bia@example.com", "senha123");
        bia.setId(2L);
        caio = new Jogador("Caio", "caio@example.com", "senha123");
        caio.setId(3L);

        partida = new Partida("Mesa Principal", 6, ana);
        partida.setId(10L);
        partida.getJogadores().add(bia);
        partida.getJogadores().add(caio);
        partida.iniciar();
    }

    @Test
    void deveDefinirPrimeiroJogadorComoDealerInicialESalvarPartida() {
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));

        DealerResponse response = partidaService.definirDealer(10L);

        assertTrue(response.sucesso());
        assertEquals("Dealer definido com sucesso.", response.mensagem());
        assertEquals(10L, response.idPartida());
        assertEquals(1L, response.idDealer());
        assertEquals("Ana", response.nomeDealer());
        assertEquals(0, response.posicaoDealer());
        assertEquals(3, response.totalJogadores());
        assertSame(ana, partida.getDealerAtual());
        verify(partidaRepository).save(partida);
        verifyNoInteractions(jogadorService, cartasJogadorRepository);
    }

    @Test
    void deveMoverPosicaoDoDealerEmCicloCompletoAposCadaMao() {
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));

        partidaService.definirDealer(10L);
        DealerResponse segundo = partidaService.moverDealer(10L);
        DealerResponse terceiro = partidaService.moverDealer(10L);
        DealerResponse voltaAoPrimeiro = partidaService.moverDealer(10L);

        assertEquals(2L, segundo.idDealer());
        assertEquals(1, segundo.posicaoDealer());
        assertEquals(3L, terceiro.idDealer());
        assertEquals(2, terceiro.posicaoDealer());
        assertEquals(1L, voltaAoPrimeiro.idDealer());
        assertEquals(0, voltaAoPrimeiro.posicaoDealer());
        assertSame(ana, partida.getDealerAtual());
        verify(partidaRepository, times(4)).save(partida);
    }

    @Test
    void deveRecusarDefinirDealerQuandoJaEstiverDefinido() {
        partida.definirDealer();
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));

        BusinessException erro = assertThrows(BusinessException.class,
                () -> partidaService.definirDealer(10L));

        assertEquals("O dealer já foi definido para esta partida.", erro.getMessage());
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveRecusarMoverDealerAntesDeDefinirInicialmente() {
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));

        BusinessException erro = assertThrows(BusinessException.class,
                () -> partidaService.moverDealer(10L));

        assertEquals("O dealer precisa ser definido antes de mover sua posição.", erro.getMessage());
        assertNull(partida.getDealerAtual());
        verify(partidaRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = StatusPartida.class, names = {"ABERTA", "FINALIZADA"})
    void deveRecusarDefinirOuMoverDealerQuandoPartidaNaoEstiverEmAndamento(StatusPartida status) {
        partida.setStatus(status);
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));

        assertThrows(BusinessException.class, () -> partidaService.definirDealer(10L));
        assertThrows(BusinessException.class, () -> partidaService.moverDealer(10L));
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveRecusarQuandoPartidaNaoExistir() {
        when(partidaRepository.buscarPorIdComBloqueio(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> partidaService.definirDealer(99L));
        assertThrows(RecursoNaoEncontradoException.class, () -> partidaService.moverDealer(99L));
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveRecusarQuandoNaoHouverJogadoresSuficientes() {
        partida.getJogadores().remove(bia);
        partida.getJogadores().remove(caio);
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));

        assertThrows(BusinessException.class, () -> partidaService.definirDealer(10L));
        verify(partidaRepository, never()).save(any());
    }
}
