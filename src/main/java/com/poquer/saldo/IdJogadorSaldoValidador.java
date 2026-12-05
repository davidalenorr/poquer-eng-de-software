package com.poquer.saldo;

import com.poquer.exception.BusinessException;

public class IdJogadorSaldoValidador extends ValidadorConsultaSaldoBase {

    @Override
    protected void executarValidacao(ContextoConsultaSaldo contexto) {
        if (contexto.getIdJogador() == null || contexto.getIdJogador() <= 0) {
            throw new BusinessException("O identificador do jogador deve ser maior que zero.");
        }
    }
}
