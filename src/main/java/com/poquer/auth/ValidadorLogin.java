package com.poquer.auth;

public interface ValidadorLogin {

    ValidadorLogin definirProximo(ValidadorLogin proximo);

    void validar(ContextoLogin contexto);
}
