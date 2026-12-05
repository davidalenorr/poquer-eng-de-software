package com.poquer.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Resultado da autenticação do jogador")
public record LoginResponse(
        @Schema(description = "Indica se o login foi autenticado com sucesso", example = "true")
        boolean autenticado,

        @Schema(description = "Mensagem com o resultado da operação", example = "Login realizado com sucesso.")
        String mensagem,

        @Schema(description = "Identificador do jogador autenticado", example = "1")
        Long idJogador,

        @Schema(description = "Nome do jogador autenticado", example = "Ana")
        String nome,

        @Schema(description = "E-mail do jogador autenticado", example = "ana@example.com")
        String email,

        @Schema(description = "Saldo atual de fichas do jogador", example = "1000.00")
        BigDecimal saldo
) {}
