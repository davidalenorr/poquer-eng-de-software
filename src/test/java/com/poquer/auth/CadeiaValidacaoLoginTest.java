package com.poquer.auth;

import com.poquer.exception.BusinessException;
import com.poquer.exception.CredenciaisInvalidasException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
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
class CadeiaValidacaoLoginTest {

    @Mock
    private JogadorRepository jogadorRepository;

    private CadeiaValidacaoLogin cadeia;
    private Jogador ana;

    @BeforeEach
    void prepararCadeia() {
        cadeia = new CadeiaValidacaoLogin(jogadorRepository);
        ana = new Jogador("Ana", "ana@example.com", "senha123");
        ana.setId(1L);
    }

    @Test
    void deveAutenticarJogadorQuandoTodosOsElosPassaremNormalizandoEmail() {
        when(jogadorRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(ana));

        Jogador autenticado = cadeia.autenticar("  ANA@Example.com  ", "senha123");

        assertSame(ana, autenticado);
        verify(jogadorRepository).findByEmail("ana@example.com");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveInterromperNoPrimeiroEloQuandoEmailEstiverAusente(String email) {
        BusinessException erro = assertThrows(BusinessException.class,
                () -> cadeia.autenticar(email, "senha123"));

        assertEquals("E-mail e senha são obrigatórios.", erro.getMessage());
        verifyNoInteractions(jogadorRepository);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveInterromperNoPrimeiroEloQuandoSenhaEstiverAusente(String senha) {
        BusinessException erro = assertThrows(BusinessException.class,
                () -> cadeia.autenticar("ana@example.com", senha));

        assertEquals("E-mail e senha são obrigatórios.", erro.getMessage());
        verifyNoInteractions(jogadorRepository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"sem-arroba", "ana@", "@example.com", "ana@dominio", "ana @example.com"})
    void deveInterromperNoSegundoEloQuandoFormatoDeEmailForInvalido(String emailInvalido) {
        BusinessException erro = assertThrows(BusinessException.class,
                () -> cadeia.autenticar(emailInvalido, "senha123"));

        assertEquals("O e-mail informado é inválido.", erro.getMessage());
        verifyNoInteractions(jogadorRepository);
    }

    @Test
    void deveInterromperNoTerceiroEloQuandoJogadorNaoExistir() {
        when(jogadorRepository.findByEmail("desconhecido@example.com")).thenReturn(Optional.empty());

        CredenciaisInvalidasException erro = assertThrows(CredenciaisInvalidasException.class,
                () -> cadeia.autenticar("desconhecido@example.com", "senha123"));

        assertEquals("E-mail ou senha inválidos.", erro.getMessage());
        verify(jogadorRepository).findByEmail("desconhecido@example.com");
    }

    @Test
    void deveInterromperNoQuartoEloQuandoSenhaNaoConferir() {
        when(jogadorRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(ana));

        CredenciaisInvalidasException erro = assertThrows(CredenciaisInvalidasException.class,
                () -> cadeia.autenticar("ana@example.com", "senhaErrada"));

        assertEquals("E-mail ou senha inválidos.", erro.getMessage());
    }

    @Test
    void devePermitirEncadearValidadoresCustomizadosSemAlterarOsExistentes() {
        ValidadorLogin elo1 = new CredenciaisPreenchidasValidador();
        ValidadorLogin elo2 = new FormatoEmailValidador();
        ValidadorLogin eloCustomizado = new ValidadorLoginBase() {
            @Override
            protected void executarValidacao(ContextoLogin contexto) {
                if (contexto.getEmailNormalizado().endsWith("@bloqueado.com")) {
                    throw new BusinessException("Domínio bloqueado.");
                }
            }
        };

        elo1.definirProximo(elo2).definirProximo(eloCustomizado);

        BusinessException erro = assertThrows(BusinessException.class,
                () -> elo1.validar(new ContextoLogin("user@bloqueado.com", "senha123")));

        assertEquals("Domínio bloqueado.", erro.getMessage());
    }
}
