package com.poquer.saldo;

public abstract class ValidadorConsultaSaldoBase implements ValidadorConsultaSaldo {

    private ValidadorConsultaSaldo proximo;

    @Override
    public ValidadorConsultaSaldo definirProximo(ValidadorConsultaSaldo proximo) {
        this.proximo = proximo;
        return proximo;
    }

    @Override
    public void validar(ContextoConsultaSaldo contexto) {
        executarValidacao(contexto);
        if (proximo != null) {
            proximo.validar(contexto);
        }
    }

    protected abstract void executarValidacao(ContextoConsultaSaldo contexto);
}
