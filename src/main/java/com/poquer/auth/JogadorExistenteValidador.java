package com.poquer.auth;

import com.poquer.exception.CredenciaisInvalidasException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;

public class JogadorExistenteValidador extends ValidadorLoginBase {

    private final JogadorRepository jogadorRepository;

    public JogadorExistenteValidador(JogadorRepository jogadorRepository) {
        this.jogadorRepository = jogadorRepository;
    }

    @Override
    protected void executarValidacao(ContextoLogin contexto) {
        String email = contexto.getEmailNormalizado() != null
                ? contexto.getEmailNormalizado()
                : contexto.getEmail().trim().toLowerCase();

        Jogador jogador = jogadorRepository.findByEmail(email)
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos."));
        contexto.setJogador(jogador);
    }
}
