package com.poquer.controller;

import com.poquer.dto.request.LiquidacaoRodadaRequest;
import com.poquer.dto.response.ErrorResponse;
import com.poquer.dto.response.LiquidacaoRodadaResponse;
import com.poquer.service.LiquidacaoRodadaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/poker")
@Tag(name = "Poker", description = "Endpoints para gerenciamento do jogo de pôquer")
public class RodadaFinanceiroController {

    private final LiquidacaoRodadaService liquidacaoRodadaService;

    public RodadaFinanceiroController(LiquidacaoRodadaService liquidacaoRodadaService) {
        this.liquidacaoRodadaService = liquidacaoRodadaService;
    }

    @Operation(
            summary = "US33 - Atualização automática de saldos após a mão com Observer",
            description = "Apura o resultado da rodada e notifica os observadores registrados para atualizar automaticamente os saldos dos jogadores de forma consistente."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Rodada liquidada e saldos atualizados com sucesso",
            content = @Content(schema = @Schema(implementation = LiquidacaoRodadaResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Cartas inválidas, aposta inválida, saldo insuficiente ou partida fora de andamento",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Partida não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @PostMapping("/{idPartida}/liquidarRodada")
    public ResponseEntity<LiquidacaoRodadaResponse> liquidarRodada(
            @PathVariable Long idPartida,
            @Valid @RequestBody LiquidacaoRodadaRequest request) {
        return ResponseEntity.ok(liquidacaoRodadaService.liquidar(idPartida, request));
    }
}
