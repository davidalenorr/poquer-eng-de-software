package com.poquer.state;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import com.poquer.model.Partida;
import com.poquer.model.StatusPartida;

public class EstadoPartidaEmAndamento implements EstadoPartida {

    @Override
    public StatusPartida getStatus() {
        return StatusPartida.EM_ANDAMENTO;
    }

    @Override
    public void iniciar(Partida partida) {
        throw new BusinessException("A partida já está em andamento.");
    }

    @Override
    public void sair(Partida partida, Jogador jogador) {
        throw new BusinessException("Não é possível sair de uma partida em andamento.");
    }
}
