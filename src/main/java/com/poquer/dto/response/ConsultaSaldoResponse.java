package com.poquer.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Saldo atual de fichas de um jogador")
public record ConsultaSaldoResponse(
        @Schema(description = "Identificador do jogador", example = "1")
        Long idJogador,

        @Schema(description = "Nome do jogador", example = "Ana")
        String nome,

        @Schema(description = "Saldo atual de fichas", example = "1000.00")
        BigDecimal saldo
) {}
