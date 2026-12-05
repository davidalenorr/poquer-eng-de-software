package com.poquer.saldo;

public interface ValidadorConsultaSaldo {

    ValidadorConsultaSaldo definirProximo(ValidadorConsultaSaldo proximo);

    void validar(ContextoConsultaSaldo contexto);
}
