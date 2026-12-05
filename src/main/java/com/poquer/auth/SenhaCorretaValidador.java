package com.poquer.auth;

import com.poquer.exception.CredenciaisInvalidasException;
import java.util.Objects;

public class SenhaCorretaValidador extends ValidadorLoginBase {

    @Override
    protected void executarValidacao(ContextoLogin contexto) {
        if (contexto.getJogador() == null
                || !Objects.equals(contexto.getJogador().getSenha(), contexto.getSenha())) {
            throw new CredenciaisInvalidasException("E-mail ou senha inválidos.");
        }
    }
}
