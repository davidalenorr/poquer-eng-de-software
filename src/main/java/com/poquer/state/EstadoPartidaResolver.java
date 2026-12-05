package com.poquer.state;

import com.poquer.exception.BusinessException;
import com.poquer.model.StatusPartida;

public final class EstadoPartidaResolver {

    private static final EstadoPartida ABERTA = new EstadoPartidaAberta();
    private static final EstadoPartida EM_ANDAMENTO = new EstadoPartidaEmAndamento();
    private static final EstadoPartida FINALIZADA = new EstadoPartidaFinalizada();

    private EstadoPartidaResolver() {}

    public static EstadoPartida resolver(StatusPartida status) {
        if (status == null) {
            throw new BusinessException("O status da partida é inválido.");
        }
        return switch (status) {
            case ABERTA -> ABERTA;
            case EM_ANDAMENTO -> EM_ANDAMENTO;
            case FINALIZADA -> FINALIZADA;
        };
    }
}
