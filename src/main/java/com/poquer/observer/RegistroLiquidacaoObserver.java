package com.poquer.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class RegistroLiquidacaoObserver implements RodadaObserver {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistroLiquidacaoObserver.class);

    private final List<ResultadoRodadaEvent> eventosRegistrados = new CopyOnWriteArrayList<>();

    @Override
    public void onRodadaEncerrada(ResultadoRodadaEvent evento) {
        eventosRegistrados.add(evento);
        LOGGER.info("Rodada liquidada na partida {}: pote={}, vencedores={}, empate={}",
                evento.idPartida(), evento.poteTotal(), evento.vencedores(), evento.empate());
    }

    public List<ResultadoRodadaEvent> getEventosRegistrados() {
        return List.copyOf(eventosRegistrados);
    }
}
