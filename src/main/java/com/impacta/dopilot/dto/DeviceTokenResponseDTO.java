package com.impacta.dopilot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados do token de dispositivo registrado")
public class DeviceTokenResponseDTO {

    @Schema(description = "ID do registro do token", example = "5f8d7e6c9b2a1c3d4e5f6a7b")
    private Long id;

    @Schema(description = "ID do usuário associado ao token", example = "user123")
    private String userId;

    @Schema(description = "Token FCM do dispositivo", example = "eFK87dCxRZqXbJfgTY5...")
    private String token;

    @Schema(description = "Identificador único do dispositivo", example = "5A9F8B12-3C4D...")
    private String deviceId;

    @Schema(description = "Modelo do dispositivo", example = "iPhone 13 Pro")
    private String deviceModel;

    @Schema(description = "Plataforma do dispositivo", example = "iOS")
    private String platform;

    @Schema(description = "Status de ativação do token", example = "true")
    private boolean active;

    @Schema(description = "Data de criação do registro", example = "2025-06-27T10:30:45")
    private LocalDateTime createdAt;

    @Schema(description = "Data da última atualização do registro", example = "2025-06-27T10:30:45")
    private LocalDateTime updatedAt;
}
