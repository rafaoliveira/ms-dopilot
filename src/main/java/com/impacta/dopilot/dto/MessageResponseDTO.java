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
@Schema(description = "Resposta padrão com mensagem")
public class MessageResponseDTO {

    @Schema(description = "Mensagem de resposta", example = "Operação realizada com sucesso")
    private String message;
}
