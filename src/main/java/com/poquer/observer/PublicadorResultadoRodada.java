package com.poquer.observer;

import com.poquer.exception.BusinessException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PublicadorResultadoRodada {

    private final List<RodadaObserver> observers = new ArrayList<>();

    public PublicadorResultadoRodada() {}

    @Autowired
    public PublicadorResultadoRodada(List<RodadaObserver> observersIniciais) {
        if (observersIniciais != null) {
            observersIniciais.forEach(this::adicionarObserver);
        }
    }

    public void adicionarObserver(RodadaObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removerObserver(RodadaObserver observer) {
        observers.remove(observer);
    }

    public List<RodadaObserver> getObservers() {
        return List.copyOf(observers);
    }

    public void notificar(ResultadoRodadaEvent evento) {
        if (evento == null) {
            throw new BusinessException("O evento de resultado da rodada é obrigatório.");
        }
        for (RodadaObserver observer : List.copyOf(observers)) {
            observer.onRodadaEncerrada(evento);
        }
    }
}
