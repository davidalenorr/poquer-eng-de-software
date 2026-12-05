package com.poquer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais para autenticação de um jogador")
public record LoginRequest(
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um e-mail válido.")
        @Schema(description = "E-mail cadastrado do jogador", example = "ana@example.com")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Schema(description = "Senha da conta do jogador", example = "senha123")
        String senha
) {}
