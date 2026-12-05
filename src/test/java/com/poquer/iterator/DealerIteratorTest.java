package com.poquer.iterator;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DealerIteratorTest {

    private Jogador ana;
    private Jogador bia;
    private Jogador caio;

    @BeforeEach
    void prepararJogadores() {
        ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        bia = new Jogador("Bia", "bia@example.com", "senha123");
        bia.setId(2L);
        caio = new Jogador("Caio", "caio@example.com", "senha123");
        caio.setId(3L);
    }

    @Test
    void devePercorrerJogadoresDeFormaCircularComecandoDoPrimeiro() {
        DealerIterator iterator = new DealerIterator(List.of(ana, bia, caio));

        assertTrue(iterator.hasNext());
        assertSame(ana, iterator.next());
        assertEquals(0, iterator.indiceAtual());
        assertSame(ana, iterator.atual());

        assertSame(bia, iterator.next());
        assertEquals(1, iterator.indiceAtual());

        assertSame(caio, iterator.next());
        assertEquals(2, iterator.indiceAtual());

        assertSame(ana, iterator.next());
        assertEquals(0, iterator.indiceAtual());
    }

    @Test
    void deveRetomarRotacaoAPartirDeUmIndiceInicialInformado() {
        DealerIterator iterator = new DealerIterator(List.of(ana, bia, caio), 2);

        assertSame(caio, iterator.atual());
        assertEquals(2, iterator.indiceAtual());

        assertSame(ana, iterator.next());
        assertEquals(0, iterator.indiceAtual());
    }

    @Test
    void deveRecusarListaNulaOuVazia() {
        assertThrows(BusinessException.class, () -> new DealerIterator(null));
        assertThrows(BusinessException.class, () -> new DealerIterator(List.of()));
    }

    @Test
    void deveRecusarIndiceInicialForaDosLimites() {
        List<Jogador> jogadores = List.of(ana, bia);

        assertThrows(BusinessException.class, () -> new DealerIterator(jogadores, -1));
        assertThrows(BusinessException.class, () -> new DealerIterator(jogadores, 2));
    }

    @Test
    void deveRecusarConsultaAoAtualAntesDaPrimeiraDefinicao() {
        DealerIterator iterator = new DealerIterator(List.of(ana, bia));

        assertThrows(BusinessException.class, iterator::atual);
        assertThrows(BusinessException.class, iterator::indiceAtual);
    }

    @Test
    void deveSerImuneAMutacaoExternaDaListaDeJogadores() {
        List<Jogador> listaMutavel = new ArrayList<>(List.of(ana, bia));
        DealerIterator iterator = new DealerIterator(listaMutavel);

        listaMutavel.clear();

        assertSame(ana, iterator.next());
        assertSame(bia, iterator.next());
        assertSame(ana, iterator.next());
    }
}
