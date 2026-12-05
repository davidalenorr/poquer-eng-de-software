package com.poquer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Dados para apurar a mão e atualizar automaticamente o saldo dos jogadores")
public record LiquidacaoRodadaRequest(
        @NotNull(message = "Informe exatamente cinco cartas comunitárias.")
        @Size(min = 5, max = 5, message = "Informe exatamente cinco cartas comunitárias.")
        @Schema(description = "As cinco cartas comunitárias reveladas na mesa")
        List<@NotNull(message = "Carta obrigatória.") @Valid CartaRequest> cartasComunitarias,

        @NotNull(message = "O valor da aposta por jogador é obrigatório.")
        @DecimalMin(value = "0.01", message = "O valor da aposta por jogador deve ser maior que zero.")
        @Schema(description = "Valor apostado por cada jogador participante na mão", example = "50.00")
        BigDecimal valorApostaPorJogador
) {}
