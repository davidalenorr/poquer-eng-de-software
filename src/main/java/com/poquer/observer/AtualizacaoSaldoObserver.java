package com.poquer.observer;

import com.poquer.exception.BusinessException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class AtualizacaoSaldoObserver implements RodadaObserver {

    private static final BigDecimal UM_CENTAVO = new BigDecimal("0.01");

    private final JogadorRepository jogadorRepository;

    public AtualizacaoSaldoObserver(JogadorRepository jogadorRepository) {
        this.jogadorRepository = jogadorRepository;
    }

    @Override
    public void onRodadaEncerrada(ResultadoRodadaEvent evento) {
        if (evento == null || evento.participantes() == null || evento.participantes().isEmpty()) {
            throw new BusinessException("É necessário informar os participantes para atualizar os saldos.");
        }
        if (evento.vencedores() == null || evento.vencedores().isEmpty()) {
            throw new BusinessException("É necessário informar ao menos um vencedor para distribuir o pote.");
        }
        if (evento.valorApostaPorJogador() == null
                || evento.valorApostaPorJogador().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("O valor da aposta por jogador deve ser maior que zero.");
        }

        BigDecimal aposta = evento.valorApostaPorJogador().setScale(2, RoundingMode.HALF_UP);
        Map<Long, Jogador> participantesPorId = new HashMap<>();

        for (Jogador jogador : evento.participantes()) {
            BigDecimal saldoAtual = jogador.getSaldo() != null
                    ? jogador.getSaldo().setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            if (saldoAtual.compareTo(aposta) < 0) {
                throw new BusinessException(String.format(
                        "O jogador %s não possui saldo suficiente para cobrir a aposta.", jogador.getNome()));
            }
            participantesPorId.put(jogador.getId(), jogador);
        }

        List<Jogador> vencedores = evento.vencedores().stream()
                .distinct()
                .map(id -> {
                    Jogador vencedor = participantesPorId.get(id);
                    if (vencedor == null) {
                        throw new BusinessException(String.format(
                                "O vencedor com id %d não faz parte dos participantes da rodada.", id));
                    }
                    return vencedor;
                })
                .toList();

        for (Jogador jogador : evento.participantes()) {
            BigDecimal novoSaldo = jogador.getSaldo().setScale(2, RoundingMode.HALF_UP).subtract(aposta);
            jogador.setSaldo(novoSaldo);
        }

        BigDecimal pote = evento.poteTotal() != null
                ? evento.poteTotal().setScale(2, RoundingMode.HALF_UP)
                : aposta.multiply(BigDecimal.valueOf(evento.participantes().size())).setScale(2, RoundingMode.HALF_UP);

        BigDecimal quantidadeVencedores = BigDecimal.valueOf(vencedores.size());
        BigDecimal cotaBase = pote.divide(quantidadeVencedores, 2, RoundingMode.DOWN);
        BigDecimal restante = pote.subtract(cotaBase.multiply(quantidadeVencedores));

        for (Jogador vencedor : vencedores) {
            BigDecimal premio = cotaBase;
            if (restante.compareTo(BigDecimal.ZERO) > 0) {
                premio = premio.add(UM_CENTAVO);
                restante = restante.subtract(UM_CENTAVO);
            }
            vencedor.setSaldo(vencedor.getSaldo().add(premio).setScale(2, RoundingMode.HALF_UP));
        }

        jogadorRepository.saveAll(evento.participantes());
    }
}
