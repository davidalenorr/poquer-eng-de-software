package com.poquer.service;

import com.poquer.dto.response.SaidaPartidaResponse;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaidaPartidaServiceTest {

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
    private Partida partida;

    @BeforeEach
    void prepararCenario() {
        ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        bia = new Jogador("Bia", "bia@example.com", "senha123");
        bia.setId(2L);
        partida = new Partida("Mesa dos Amigos", 6, ana);
        partida.setId(10L);
        partida.getJogadores().add(bia);
    }

    @Test
    void deveRemoverJogadorESalvarPartidaQuandoMesaEstiverAberta() {
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));
        when(jogadorService.buscarPorId(2L)).thenReturn(bia);

        SaidaPartidaResponse response = partidaService.sair(10L, 2L);

        assertTrue(response.sucesso());
        assertEquals("Jogador saiu da partida com sucesso.", response.mensagem());
        assertEquals(10L, response.idPartida());
        assertEquals(2L, response.idJogador());
        assertEquals(StatusPartida.ABERTA, response.statusPartida());
        assertEquals(1, response.numeroJogadoresPresentes());
        assertFalse(partida.isJogadorParticipando(2L));
        verify(partidaRepository).save(partida);
        verifyNoInteractions(cartasJogadorRepository);
    }

    @Test
    void deveFinalizarMesaAoSairUltimoJogador() {
        partida.getJogadores().remove(bia);
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));
        when(jogadorService.buscarPorId(1L)).thenReturn(ana);

        SaidaPartidaResponse response = partidaService.sair(10L, 1L);

        assertEquals(StatusPartida.FINALIZADA, response.statusPartida());
        assertEquals(0, response.numeroJogadoresPresentes());
        verify(partidaRepository).save(partida);
    }

    @Test
    void deveRecusarQuandoPartidaNaoExistir() {
        when(partidaRepository.buscarPorIdComBloqueio(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> partidaService.sair(99L, 1L));

        verify(partidaRepository, never()).save(any());
        verifyNoInteractions(jogadorService, cartasJogadorRepository);
    }

    @Test
    void deveRecusarQuandoJogadorNaoExistir() {
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));
        when(jogadorService.buscarPorId(99L))
                .thenThrow(new RecursoNaoEncontradoException("Jogador não encontrado."));

        assertThrows(RecursoNaoEncontradoException.class, () -> partidaService.sair(10L, 99L));

        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveRecusarQuandoPartidaEstiverEmAndamentoSemSalvarAlteracoes() {
        partida.iniciar();
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));
        when(jogadorService.buscarPorId(2L)).thenReturn(bia);

        BusinessException erro = assertThrows(BusinessException.class, () -> partidaService.sair(10L, 2L));

        assertEquals("Não é possível sair de uma partida em andamento.", erro.getMessage());
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveRecusarQuandoJogadorNaoParticiparDaPartida() {
        Jogador caio = new Jogador("Caio", "caio@example.com", "senha123");
        caio.setId(3L);
        when(partidaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(partida));
        when(jogadorService.buscarPorId(3L)).thenReturn(caio);

        BusinessException erro = assertThrows(BusinessException.class, () -> partidaService.sair(10L, 3L));

        assertEquals("O jogador informado não está participando desta partida.", erro.getMessage());
        verify(partidaRepository, never()).save(any());
    }
}
