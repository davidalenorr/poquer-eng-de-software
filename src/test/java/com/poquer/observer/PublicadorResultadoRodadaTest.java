package com.poquer.observer;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class PublicadorResultadoRodadaTest {

    @Test
    void deveNotificarTodosOsObserversRegistradosSemDuplicidade() {
        RodadaObserver primeiro = mock(RodadaObserver.class);
        RodadaObserver segundo = mock(RodadaObserver.class);
        PublicadorResultadoRodada publicador = new PublicadorResultadoRodada();
        publicador.adicionarObserver(primeiro);
        publicador.adicionarObserver(primeiro);
        publicador.adicionarObserver(segundo);
        publicador.adicionarObserver(null);

        ResultadoRodadaEvent evento = criarEvento();
        publicador.notificar(evento);

        assertEquals(2, publicador.getObservers().size());
        verify(primeiro).onRodadaEncerrada(evento);
        verify(segundo).onRodadaEncerrada(evento);
    }

    @Test
    void naoDeveNotificarObserverAposRemocao() {
        RodadaObserver ativo = mock(RodadaObserver.class);
        RodadaObserver removido = mock(RodadaObserver.class);
        PublicadorResultadoRodada publicador = new PublicadorResultadoRodada(List.of(ativo, removido));
        publicador.removerObserver(removido);

        ResultadoRodadaEvent evento = criarEvento();
        publicador.notificar(evento);

        verify(ativo).onRodadaEncerrada(evento);
        verifyNoInteractions(removido);
    }

    @Test
    void deveRegistrarEventoNoRegistroLiquidacaoObserver() {
        RegistroLiquidacaoObserver registro = new RegistroLiquidacaoObserver();
        PublicadorResultadoRodada publicador = new PublicadorResultadoRodada(List.of(registro));
        ResultadoRodadaEvent evento = criarEvento();

        publicador.notificar(evento);

        assertEquals(1, registro.getEventosRegistrados().size());
        assertEquals(evento, registro.getEventosRegistrados().get(0));
    }

    @Test
    void deveRecusarEventoNulo() {
        PublicadorResultadoRodada publicador = new PublicadorResultadoRodada();

        assertThrows(BusinessException.class, () -> publicador.notificar(null));
    }

    private ResultadoRodadaEvent criarEvento() {
        Jogador ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        return new ResultadoRodadaEvent(
                10L, List.of(ana), List.of(1L), new BigDecimal("50.00"), new BigDecimal("50.00"), false);
    }
}
