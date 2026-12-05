package com.poquer.auth;

import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import org.springframework.stereotype.Component;

@Component
public class CadeiaValidacaoLogin {

    private final ValidadorLogin inicioCadeia;

    public CadeiaValidacaoLogin(JogadorRepository jogadorRepository) {
        ValidadorLogin credenciaisPreenchidas = new CredenciaisPreenchidasValidador();
        ValidadorLogin formatoEmail = new FormatoEmailValidador();
        ValidadorLogin jogadorExistente = new JogadorExistenteValidador(jogadorRepository);
        ValidadorLogin senhaCorreta = new SenhaCorretaValidador();

        credenciaisPreenchidas
                .definirProximo(formatoEmail)
                .definirProximo(jogadorExistente)
                .definirProximo(senhaCorreta);

        this.inicioCadeia = credenciaisPreenchidas;
    }

    public Jogador autenticar(String email, String senha) {
        ContextoLogin contexto = new ContextoLogin(email, senha);
        inicioCadeia.validar(contexto);
        return contexto.getJogador();
    }
}
