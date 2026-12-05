package com.poquer.service;

import com.poquer.auth.CadeiaValidacaoLogin;
import com.poquer.dto.response.ConsultaSaldoResponse;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultaSaldoServiceTest {

    @Mock
    private JogadorRepository jogadorRepository;

    @Mock
    private CadeiaValidacaoLogin cadeiaValidacaoLogin;

    private JogadorService jogadorService;

    @BeforeEach
    void prepararService() {
        jogadorService = new JogadorService(jogadorRepository, cadeiaValidacaoLogin);
    }

    @Test
    void deveConsultarSaldoDoJogadorPelaFachada() {
        Jogador ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        ana.setSaldo(new BigDecimal("1250.50"));
        when(jogadorRepository.findById(1L)).thenReturn(Optional.of(ana));

        ConsultaSaldoResponse response = jogadorService.consultarSaldo(1L);

        assertEquals(1L, response.idJogador());
        assertEquals("Ana", response.nome());
        assertEquals(new BigDecimal("1250.50"), response.saldo());
        verify(jogadorRepository).findById(1L);
        verifyNoInteractions(cadeiaValidacaoLogin);
    }

    @Test
    void deveInformarQuandoJogadorNaoExistir() {
        when(jogadorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> jogadorService.consultarSaldo(99L));

        verify(jogadorRepository).findById(99L);
        verifyNoInteractions(cadeiaValidacaoLogin);
    }
}
