package com.poquer.iterator;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import java.util.List;

public class DealerIterator implements CircularIterator<Jogador> {

    private final List<Jogador> jogadores;
    private Integer indiceAtual;

    public DealerIterator(List<Jogador> jogadores) {
        this(jogadores, null);
    }

    public DealerIterator(List<Jogador> jogadores, Integer indiceInicial) {
        if (jogadores == null || jogadores.isEmpty()) {
            throw new BusinessException("A partida não possui jogadores para definir o dealer.");
        }
        if (indiceInicial != null && (indiceInicial < 0 || indiceInicial >= jogadores.size())) {
            throw new BusinessException("A posição atual do dealer é inválida.");
        }
        this.jogadores = List.copyOf(jogadores);
        this.indiceAtual = indiceInicial;
    }

    @Override
    public boolean hasNext() {
        return !jogadores.isEmpty();
    }

    @Override
    public Jogador next() {
        if (indiceAtual == null) {
            indiceAtual = 0;
        } else {
            indiceAtual = (indiceAtual + 1) % jogadores.size();
        }
        return jogadores.get(indiceAtual);
    }

    @Override
    public Jogador atual() {
        if (indiceAtual == null) {
            throw new BusinessException("O dealer ainda não foi definido para esta partida.");
        }
        return jogadores.get(indiceAtual);
    }

    @Override
    public int indiceAtual() {
        if (indiceAtual == null) {
            throw new BusinessException("O dealer ainda não foi definido para esta partida.");
        }
        return indiceAtual;
    }
}
