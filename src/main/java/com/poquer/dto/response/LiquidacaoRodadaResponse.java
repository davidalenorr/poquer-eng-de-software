package com.poquer.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Resultado da apuração da mão com atualização automática dos saldos")
public record LiquidacaoRodadaResponse(
        @Schema(description = "Resultado detalhado da apuração das mãos")
        ApuracaoRodadaResponse apuracao,

        @Schema(description = "Valor apostado por cada participante na mão", example = "50.00")
        BigDecimal valorApostaPorJogador,

        @Schema(description = "Valor total acumulado no pote da mão", example = "100.00")
        BigDecimal poteTotal,

        @Schema(description = "Saldos atualizados de todos os participantes após a mão")
        List<SaldoJogadorResponse> saldosAtualizados
) {}
