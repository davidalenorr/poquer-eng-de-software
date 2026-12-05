package com.poquer.saldo;

import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import org.springframework.stereotype.Component;

@Component
public class CadeiaValidacaoConsultaSaldo {

    private final ValidadorConsultaSaldo inicioCadeia;

    public CadeiaValidacaoConsultaSaldo(JogadorRepository jogadorRepository) {
        ValidadorConsultaSaldo idValido = new IdJogadorSaldoValidador();
        ValidadorConsultaSaldo jogadorExistente = new JogadorExistenteSaldoValidador(jogadorRepository);
        idValido.definirProximo(jogadorExistente);
        this.inicioCadeia = idValido;
    }

    public Jogador buscarJogador(Long idJogador) {
        ContextoConsultaSaldo contexto = new ContextoConsultaSaldo(idJogador);
        inicioCadeia.validar(contexto);
        return contexto.getJogador();
    }
}
