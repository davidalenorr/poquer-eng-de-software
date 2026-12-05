package com.poquer.service;

import com.poquer.dto.request.ApuracaoRodadaRequest;
import com.poquer.dto.request.LiquidacaoRodadaRequest;
import com.poquer.dto.response.ApuracaoRodadaResponse;
import com.poquer.dto.response.LiquidacaoRodadaResponse;
import com.poquer.dto.response.SaldoJogadorResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.model.Jogador;
import com.poquer.model.Partida;
import com.poquer.observer.PublicadorResultadoRodada;
import com.poquer.observer.ResultadoRodadaEvent;
import com.poquer.repository.PartidaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Fachada da liquidação financeira pós-mão (US33) integrada ao padrão Observer. */
@Service
public class LiquidacaoRodadaService {

    private final PartidaRepository partidaRepository;
    private final ApuracaoRodadaService apuracaoRodadaService;
    private final PublicadorResultadoRodada publicadorResultadoRodada;

    public LiquidacaoRodadaService(
            PartidaRepository partidaRepository,
            ApuracaoRodadaService apuracaoRodadaService,
            PublicadorResultadoRodada publicadorResultadoRodada) {
        this.partidaRepository = partidaRepository;
        this.apuracaoRodadaService = apuracaoRodadaService;
        this.publicadorResultadoRodada = publicadorResultadoRodada;
    }

    @Transactional
    public LiquidacaoRodadaResponse liquidar(Long idPartida, LiquidacaoRodadaRequest request) {
        if (request == null || request.valorApostaPorJogador() == null
                || request.valorApostaPorJogador().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("O valor da aposta por jogador deve ser maior que zero.");
        }

        Partida partida = partidaRepository.buscarPorIdComBloqueio(idPartida)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        String.format("Partida com id %d não foi encontrada.", idPartida)));

        BigDecimal aposta = request.valorApostaPorJogador().setScale(2, RoundingMode.HALF_UP);
        for (Jogador jogador : partida.getJogadores()) {
            BigDecimal saldo = jogador.getSaldo() != null ? jogador.getSaldo() : BigDecimal.ZERO;
            if (saldo.compareTo(aposta) < 0) {
                throw new BusinessException(String.format(
                        "O jogador %s não possui saldo suficiente para cobrir a aposta.", jogador.getNome()));
            }
        }

        ApuracaoRodadaResponse apuracao = apuracaoRodadaService.apurar(
                idPartida, new ApuracaoRodadaRequest(request.cartasComunitarias()));

        BigDecimal poteTotal = aposta.multiply(BigDecimal.valueOf(partida.getJogadores().size()))
                .setScale(2, RoundingMode.HALF_UP);

        ResultadoRodadaEvent evento = new ResultadoRodadaEvent(
                idPartida,
                List.copyOf(partida.getJogadores()),
                apuracao.vencedores(),
                aposta,
                poteTotal,
                apuracao.empate());

        publicadorResultadoRodada.notificar(evento);

        Set<Long> idsVencedores = new HashSet<>(apuracao.vencedores());
        List<SaldoJogadorResponse> saldosAtualizados = partida.getJogadores().stream()
                .map(jogador -> new SaldoJogadorResponse(
                        jogador.getId(),
                        jogador.getNome(),
                        jogador.getSaldo(),
                        idsVencedores.contains(jogador.getId())))
                .toList();

        return new LiquidacaoRodadaResponse(apuracao, aposta, poteTotal, saldosAtualizados);
    }
}
