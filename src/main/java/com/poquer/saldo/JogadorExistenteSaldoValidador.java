package com.poquer.saldo;

import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.repository.JogadorRepository;

public class JogadorExistenteSaldoValidador extends ValidadorConsultaSaldoBase {

    private final JogadorRepository jogadorRepository;

    public JogadorExistenteSaldoValidador(JogadorRepository jogadorRepository) {
        this.jogadorRepository = jogadorRepository;
    }

    @Override
    protected void executarValidacao(ContextoConsultaSaldo contexto) {
        contexto.setJogador(jogadorRepository.findById(contexto.getIdJogador())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        String.format("Jogador com id %d não foi encontrado.", contexto.getIdJogador()))));
    }
}
