package com.poquer.state;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import com.poquer.model.Partida;
import com.poquer.model.StatusPartida;
import java.time.LocalDateTime;

public class EstadoPartidaAberta implements EstadoPartida {

    @Override
    public StatusPartida getStatus() {
        return StatusPartida.ABERTA;
    }

    @Override
    public void iniciar(Partida partida) {
        if (partida.getNumeroJogadoresPresentes() < partida.getMinJogadores()) {
            throw new BusinessException(String.format(
                    "A partida precisa de pelo menos %d jogadores para ser iniciada.",
                    partida.getMinJogadores()));
        }
        partida.setStatus(StatusPartida.EM_ANDAMENTO);
        partida.setDataInicio(LocalDateTime.now());
    }

    @Override
    public void sair(Partida partida, Jogador jogador) {
        if (jogador == null || jogador.getId() == null) {
            throw new BusinessException("O jogador deve estar cadastrado para sair da partida.");
        }
        if (!partida.isJogadorParticipando(jogador.getId())) {
            throw new BusinessException("O jogador informado não está participando desta partida.");
        }

        partida.getJogadores().removeIf(participante -> jogador.getId().equals(participante.getId()));

        if (partida.getNumeroJogadoresPresentes() == 0) {
            partida.setStatus(StatusPartida.FINALIZADA);
            return;
        }

        if (partida.getCriador() != null && jogador.getId().equals(partida.getCriador().getId())) {
            partida.setCriador(partida.getJogadores().get(0));
        }
    }
}
