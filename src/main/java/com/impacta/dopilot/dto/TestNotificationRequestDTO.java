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
@Schema(description = "Dados para envio de notificação de teste")
public class TestNotificationRequestDTO {

    @Schema(description = "Título da notificação", example = "Notificação de Teste")
    private String title;

    @Schema(description = "Conteúdo da notificação", example = "Esta é uma notificação de teste do DOPilot")
    private String body;
}
