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
@Schema(description = "Contagem de notificações não lidas")
public class UnreadCountDTO {

    @Schema(description = "Número de notificações não lidas", example = "5")
    private Long unreadCount;
}
