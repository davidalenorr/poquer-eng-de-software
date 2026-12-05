package com.poquer.state;

import com.poquer.model.Jogador;
import com.poquer.model.Partida;
import com.poquer.model.StatusPartida;

public interface EstadoPartida {

    StatusPartida getStatus();

    void iniciar(Partida partida);

    void sair(Partida partida, Jogador jogador);
}
