package com.poquer.auth;

import com.poquer.exception.BusinessException;

public class CredenciaisPreenchidasValidador extends ValidadorLoginBase {

    @Override
    protected void executarValidacao(ContextoLogin contexto) {
        if (contexto == null
                || contexto.getEmail() == null || contexto.getEmail().isBlank()
                || contexto.getSenha() == null || contexto.getSenha().isBlank()) {
            throw new BusinessException("E-mail e senha são obrigatórios.");
        }
    }
}
