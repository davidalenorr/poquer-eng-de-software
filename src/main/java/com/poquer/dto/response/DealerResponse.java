package com.poquer.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado da definição ou movimentação do dealer na partida")
public record DealerResponse(
        @Schema(description = "Indica se a operação foi concluída com sucesso", example = "true")
        boolean sucesso,

        @Schema(description = "Mensagem com o resultado da operação", example = "Dealer definido com sucesso.")
        String mensagem,

        @Schema(description = "Identificador da partida", example = "1")
        Long idPartida,

        @Schema(description = "Identificador do jogador definido como dealer", example = "2")
        Long idDealer,

        @Schema(description = "Nome do jogador definido como dealer", example = "Bia")
        String nomeDealer,

        @Schema(description = "Posição (índice) do dealer na mesa", example = "1")
        int posicaoDealer,

        @Schema(description = "Quantidade total de jogadores na mesa", example = "3")
        int totalJogadores
) {}
