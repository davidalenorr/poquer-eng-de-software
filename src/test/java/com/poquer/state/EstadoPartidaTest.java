package com.poquer.state;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import com.poquer.model.Partida;
import com.poquer.model.StatusPartida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstadoPartidaTest {

    private Jogador ana;
    private Jogador bia;
    private Jogador caio;
    private Partida partida;

    @BeforeEach
    void prepararMesa() {
        ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        bia = new Jogador("Bia", "bia@example.com", "senha123");
        bia.setId(2L);
        caio = new Jogador("Caio", "caio@example.com", "senha123");
        caio.setId(3L);

        partida = new Partida("Mesa Principal", 6, ana);
        partida.setId(10L);
        partida.getJogadores().add(bia);
    }

    @Test
    void deveResolverCadaEstadoCorrespondenteAoStatus() {
        assertInstanceOf(EstadoPartidaAberta.class, EstadoPartidaResolver.resolver(StatusPartida.ABERTA));
        assertInstanceOf(EstadoPartidaEmAndamento.class, EstadoPartidaResolver.resolver(StatusPartida.EM_ANDAMENTO));
        assertInstanceOf(EstadoPartidaFinalizada.class, EstadoPartidaResolver.resolver(StatusPartida.FINALIZADA));
        assertEquals(StatusPartida.ABERTA, EstadoPartidaResolver.resolver(StatusPartida.ABERTA).getStatus());
        assertEquals(StatusPartida.EM_ANDAMENTO, EstadoPartidaResolver.resolver(StatusPartida.EM_ANDAMENTO).getStatus());
        assertEquals(StatusPartida.FINALIZADA, EstadoPartidaResolver.resolver(StatusPartida.FINALIZADA).getStatus());
    }

    @Test
    void deveRecusarStatusNuloAoResolverEstado() {
        BusinessException erro = assertThrows(BusinessException.class,
                () -> EstadoPartidaResolver.resolver(null));

        assertEquals("O status da partida é inválido.", erro.getMessage());
    }

    @Test
    void devePermitirSaidaDeParticipanteEmPartidaAbertaMantendoMesaAberta() {
        partida.sair(bia);

        assertEquals(StatusPartida.ABERTA, partida.getStatus());
        assertEquals(1, partida.getNumeroJogadoresPresentes());
        assertTrue(partida.isJogadorParticipando(1L));
        assertFalse(partida.isJogadorParticipando(2L));
        assertSame(ana, partida.getCriador());
    }

    @Test
    void deveTransferirCriadorQuandoCriadorSaiMasAindaHaJogadores() {
        partida.sair(ana);

        assertEquals(StatusPartida.ABERTA, partida.getStatus());
        assertEquals(1, partida.getNumeroJogadoresPresentes());
        assertSame(bia, partida.getCriador());
        assertFalse(partida.isJogadorParticipando(1L));
        assertTrue(partida.isJogadorParticipando(2L));
    }

    @Test
    void deveFinalizarPartidaQuandoUltimoJogadorSaiDaMesaAberta() {
        partida.sair(bia);
        partida.sair(ana);

        assertEquals(StatusPartida.FINALIZADA, partida.getStatus());
        assertEquals(0, partida.getNumeroJogadoresPresentes());
        assertInstanceOf(EstadoPartidaFinalizada.class, partida.getEstadoAtual());
    }

    @Test
    void deveRecusarSaidaDeJogadorQueNaoParticipaDaPartida() {
        BusinessException erro = assertThrows(BusinessException.class, () -> partida.sair(caio));

        assertEquals("O jogador informado não está participando desta partida.", erro.getMessage());
        assertEquals(2, partida.getNumeroJogadoresPresentes());
    }

    @Test
    void deveRecusarSaidaDeJogadorNuloOuSemId() {
        Jogador semId = new Jogador("Sem ID", "semid@example.com", "senha123");

        assertThrows(BusinessException.class, () -> partida.sair(null));
        assertThrows(BusinessException.class, () -> partida.sair(semId));
    }

    @Test
    void deveRecusarSaidaQuandoPartidaEstiverEmAndamento() {
        partida.iniciar();

        BusinessException erro = assertThrows(BusinessException.class, () -> partida.sair(bia));

        assertEquals("Não é possível sair de uma partida em andamento.", erro.getMessage());
        assertEquals(StatusPartida.EM_ANDAMENTO, partida.getStatus());
        assertEquals(2, partida.getNumeroJogadoresPresentes());
    }

    @Test
    void deveRecusarSaidaQuandoPartidaEstiverFinalizada() {
        partida.setStatus(StatusPartida.FINALIZADA);

        BusinessException erro = assertThrows(BusinessException.class, () -> partida.sair(bia));

        assertEquals("Não é possível sair de uma partida já finalizada.", erro.getMessage());
    }

    @Test
    void deveIniciarPartidaAbertaComJogadoresSuficientesEImpedirNovoInicio() {
        partida.iniciar();

        assertEquals(StatusPartida.EM_ANDAMENTO, partida.getStatus());
        assertNotNull(partida.getDataInicio());

        BusinessException erroEmAndamento = assertThrows(BusinessException.class, () -> partida.iniciar());
        assertEquals("A partida já está em andamento.", erroEmAndamento.getMessage());
    }

    @Test
    void deveRecusarInicioQuandoHouverMenosJogadoresQueOMinimoOuPartidaFinalizada() {
        partida.sair(bia);

        BusinessException erroMinimo = assertThrows(BusinessException.class, () -> partida.iniciar());
        assertEquals("A partida precisa de pelo menos 2 jogadores para ser iniciada.", erroMinimo.getMessage());

        partida.sair(ana);
        BusinessException erroFinalizada = assertThrows(BusinessException.class, () -> partida.iniciar());
        assertEquals("A partida já foi finalizada.", erroFinalizada.getMessage());
    }
}
