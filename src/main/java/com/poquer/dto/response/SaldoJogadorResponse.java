package com.poquer.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Saldo atualizado de um jogador após o encerramento da mão")
public record SaldoJogadorResponse(
        @Schema(description = "Identificador do jogador", example = "1")
        Long idJogador,

        @Schema(description = "Nome do jogador", example = "Ana")
        String nome,

        @Schema(description = "Saldo atualizado do jogador após a mão", example = "1050.00")
        BigDecimal saldoAtual,

        @Schema(description = "Indica se o jogador venceu a mão", example = "true")
        boolean vencedor
) {}
