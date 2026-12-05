package com.poquer.saldo;

import com.poquer.model.Jogador;

public class ContextoConsultaSaldo {

    private final Long idJogador;
    private Jogador jogador;

    public ContextoConsultaSaldo(Long idJogador) {
        this.idJogador = idJogador;
    }

    public Long getIdJogador() {
        return idJogador;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public void setJogador(Jogador jogador) {
        this.jogador = jogador;
    }
}
