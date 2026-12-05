package com.poquer.auth;

public abstract class ValidadorLoginBase implements ValidadorLogin {

    private ValidadorLogin proximo;

    @Override
    public ValidadorLogin definirProximo(ValidadorLogin proximo) {
        this.proximo = proximo;
        return proximo;
    }

    @Override
    public void validar(ContextoLogin contexto) {
        executarValidacao(contexto);
        if (proximo != null) {
            proximo.validar(contexto);
        }
    }

    protected abstract void executarValidacao(ContextoLogin contexto);
}
