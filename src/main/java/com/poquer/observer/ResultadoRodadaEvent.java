package com.poquer.observer;

import com.poquer.model.Jogador;
import java.math.BigDecimal;
import java.util.List;

public record ResultadoRodadaEvent(
        Long idPartida,
        List<Jogador> participantes,
        List<Long> vencedores,
        BigDecimal valorApostaPorJogador,
        BigDecimal poteTotal,
        boolean empate
) {}
