package com.impacta.dopilot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta de erro do serviço")
public class ErrorResponseDTO {

    @Schema(description = "Tipo do erro", example = "Serviço de notificação indisponível")
    private String error;

    @Schema(description = "Mensagem detalhada do erro", example = "Não foi possível conectar ao servidor FCM")
    private String message;
}
