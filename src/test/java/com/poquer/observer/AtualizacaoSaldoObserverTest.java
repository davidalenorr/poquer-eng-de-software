package com.poquer.observer;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AtualizacaoSaldoObserverTest {

    @Mock
    private JogadorRepository jogadorRepository;

    private AtualizacaoSaldoObserver observer;
    private Jogador ana;
    private Jogador bia;
    private Jogador caio;

    @BeforeEach
    void prepararJogadores() {
        observer = new AtualizacaoSaldoObserver(jogadorRepository);
        ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        ana.setSaldo(new BigDecimal("1000.00"));
        bia = new Jogador("Bia", "bia@example.com", "senha123");
        bia.setId(2L);
        bia.setSaldo(new BigDecimal("1000.00"));
        caio = new Jogador("Caio", "caio@example.com", "senha123");
        caio.setId(3L);
        caio.setSaldo(new BigDecimal("1000.00"));
    }

    @Test
    void deveDebitarApostasECreditarPoteAoVencedorUnico() {
        List<Jogador> participantes = List.of(ana, bia);
        ResultadoRodadaEvent evento = new ResultadoRodadaEvent(
                10L, participantes, List.of(1L), new BigDecimal("50.00"), new BigDecimal("100.00"), false);

        observer.onRodadaEncerrada(evento);

        assertEquals(new BigDecimal("1050.00"), ana.getSaldo());
        assertEquals(new BigDecimal("950.00"), bia.getSaldo());
        verify(jogadorRepository).saveAll(participantes);
    }

    @Test
    void deveDividirPoteIgualmenteEmCasoDeEmpateEntreDoisJogadores() {
        List<Jogador> participantes = List.of(ana, bia, caio);
        ResultadoRodadaEvent evento = new ResultadoRodadaEvent(
                10L, participantes, List.of(1L, 2L), new BigDecimal("100.00"), new BigDecimal("300.00"), true);

        observer.onRodadaEncerrada(evento);

        assertEquals(new BigDecimal("1050.00"), ana.getSaldo());
        assertEquals(new BigDecimal("1050.00"), bia.getSaldo());
        assertEquals(new BigDecimal("900.00"), caio.getSaldo());
        assertEquals(new BigDecimal("3000.00"), ana.getSaldo().add(bia.getSaldo()).add(caio.getSaldo()));
        verify(jogadorRepository).saveAll(participantes);
    }

    @Test
    void devePreservarSomaTotalDosSaldosAoDividirPoteComCentavosResiduais() {
        List<Jogador> participantes = List.of(ana, bia, caio);
        ResultadoRodadaEvent evento = new ResultadoRodadaEvent(
                10L, participantes, List.of(1L, 2L, 3L), new BigDecimal("33.33"), new BigDecimal("100.00"), true);

        observer.onRodadaEncerrada(evento);

        assertEquals(new BigDecimal("1000.01"), ana.getSaldo());
        assertEquals(new BigDecimal("1000.00"), bia.getSaldo());
        assertEquals(new BigDecimal("1000.00"), caio.getSaldo());
        verify(jogadorRepository).saveAll(participantes);
    }

    @Test
    void deveRecusarQuandoAlgumJogadorNaoTiverSaldoSuficienteSemAlterarSaldos() {
        bia.setSaldo(new BigDecimal("20.00"));
        ResultadoRodadaEvent evento = new ResultadoRodadaEvent(
                10L, List.of(ana, bia), List.of(1L), new BigDecimal("50.00"), new BigDecimal("100.00"), false);

        BusinessException erro = assertThrows(BusinessException.class,
                () -> observer.onRodadaEncerrada(evento));

        assertEquals("O jogador Bia não possui saldo suficiente para cobrir a aposta.", erro.getMessage());
        assertEquals(new BigDecimal("1000.00"), ana.getSaldo());
        assertEquals(new BigDecimal("20.00"), bia.getSaldo());
        verifyNoInteractions(jogadorRepository);
    }

    @Test
    void deveRecusarVencedorQueNaoParticipaDaRodadaOuDadosInvalidos() {
        ResultadoRodadaEvent vencedorEstranho = new ResultadoRodadaEvent(
                10L, List.of(ana, bia), List.of(99L), new BigDecimal("50.00"), new BigDecimal("100.00"), false);
        ResultadoRodadaEvent apostaZero = new ResultadoRodadaEvent(
                10L, List.of(ana, bia), List.of(1L), BigDecimal.ZERO, BigDecimal.ZERO, false);
        ResultadoRodadaEvent semParticipantes = new ResultadoRodadaEvent(
                10L, List.of(), List.of(1L), new BigDecimal("50.00"), new BigDecimal("50.00"), false);
        ResultadoRodadaEvent semVencedores = new ResultadoRodadaEvent(
                10L, List.of(ana, bia), List.of(), new BigDecimal("50.00"), new BigDecimal("100.00"), false);

        assertThrows(BusinessException.class, () -> observer.onRodadaEncerrada(vencedorEstranho));
        assertThrows(BusinessException.class, () -> observer.onRodadaEncerrada(apostaZero));
        assertThrows(BusinessException.class, () -> observer.onRodadaEncerrada(semParticipantes));
        assertThrows(BusinessException.class, () -> observer.onRodadaEncerrada(semVencedores));
        verifyNoInteractions(jogadorRepository);
    }
}
