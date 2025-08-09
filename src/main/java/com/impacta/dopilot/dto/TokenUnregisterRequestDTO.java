package com.impacta.dopilot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requisição para desativação de token")
public class TokenUnregisterRequestDTO {

    @NotBlank(message = "Token é obrigatório")
    @Schema(description = "Token FCM do dispositivo a ser desativado", example = "eFK87dCxRZqXbJfgTY5...")
    private String token;
}
