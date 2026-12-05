package com.poquer.dto.response;

import com.poquer.model.StatusPartida;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado da saída de um jogador de uma mesa")
public record SaidaPartidaResponse(
        @Schema(description = "Indica se o jogador saiu da partida", example = "true")
        boolean sucesso,

        @Schema(description = "Mensagem com o resultado da operação", example = "Jogador saiu da partida com sucesso.")
        String mensagem,

        @Schema(description = "Identificador da partida", example = "1")
        Long idPartida,

        @Schema(description = "Identificador do jogador", example = "2")
        Long idJogador,

        @Schema(description = "Status atual da partida após a saída", example = "ABERTA")
        StatusPartida statusPartida,

        @Schema(description = "Quantidade de jogadores restantes na mesa", example = "1")
        int numeroJogadoresPresentes
) {}
