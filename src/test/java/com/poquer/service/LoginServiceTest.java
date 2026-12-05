package com.poquer.service;

import com.poquer.auth.CadeiaValidacaoLogin;
import com.poquer.dto.request.LoginRequest;
import com.poquer.dto.response.LoginResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.CredenciaisInvalidasException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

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
    void deveDelegarValidacaoParaCadeiaERetornarDadosDoJogadorAutenticado() {
        Jogador ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
        ana.setSaldo(BigDecimal.valueOf(1250.00));
        when(cadeiaValidacaoLogin.autenticar("ana@example.com", "senha123")).thenReturn(ana);

        LoginResponse response = jogadorService.login(new LoginRequest("ana@example.com", "senha123"));

        assertTrue(response.autenticado());
        assertEquals("Login realizado com sucesso.", response.mensagem());
        assertEquals(1L, response.idJogador());
        assertEquals("Ana", response.nome());
        assertEquals("ana@example.com", response.email());
        assertEquals(BigDecimal.valueOf(1250.00), response.saldo());
        verify(cadeiaValidacaoLogin).autenticar("ana@example.com", "senha123");
        verifyNoInteractions(jogadorRepository);
    }

    @Test
    void deveRecusarRequisicaoNula() {
        BusinessException erro = assertThrows(BusinessException.class, () -> jogadorService.login(null));

        assertEquals("E-mail e senha são obrigatórios.", erro.getMessage());
        verifyNoInteractions(cadeiaValidacaoLogin);
    }

    @Test
    void devePropagarExcecaoQuandoCadeiaRecusarCredenciais() {
        when(cadeiaValidacaoLogin.autenticar("ana@example.com", "errada"))
                .thenThrow(new CredenciaisInvalidasException("E-mail ou senha inválidos."));

        assertThrows(CredenciaisInvalidasException.class,
                () -> jogadorService.login(new LoginRequest("ana@example.com", "errada")));
    }
}
