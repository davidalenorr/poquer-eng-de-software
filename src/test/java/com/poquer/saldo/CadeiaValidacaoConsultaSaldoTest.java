package com.poquer.saldo;

import com.poquer.exception.BusinessException;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadeiaValidacaoConsultaSaldoTest {

    @Mock
    private JogadorRepository jogadorRepository;

    private CadeiaValidacaoConsultaSaldo cadeia;

    @BeforeEach
    void prepararCadeia() {
        cadeia = new CadeiaValidacaoConsultaSaldo(jogadorRepository);
    }

    @Test
    void deveBuscarJogadorDepoisDeValidarId() {
        Jogador jogador = new Jogador("Ana", "ana@example.com", "senha123");
        jogador.setId(1L);
        when(jogadorRepository.findById(1L)).thenReturn(Optional.of(jogador));

        assertSame(jogador, cadeia.buscarJogador(1L));

        verify(jogadorRepository).findById(1L);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void deveInterromperCadeiaQuandoIdForNuloOuNaoPositivo(Long idJogador) {
        BusinessException erro = assertThrows(BusinessException.class,
                () -> cadeia.buscarJogador(idJogador));

        assertEquals("O identificador do jogador deve ser maior que zero.", erro.getMessage());
        verifyNoInteractions(jogadorRepository);
    }

    @Test
    void deveInformarQuandoJogadorNaoExistir() {
        when(jogadorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> cadeia.buscarJogador(99L));

        verify(jogadorRepository).findById(99L);
    }
}
