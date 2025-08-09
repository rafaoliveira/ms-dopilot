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
@Schema(description = "Dados para registro de token de dispositivo")
public class DeviceTokenRequestDTO {

    @NotBlank(message = "Token é obrigatório")
    @Schema(description = "Token FCM do dispositivo", example = "eFK87dCxRZqXbJfgTY5...")
    private String token;

    @NotBlank(message = "DeviceId é obrigatório")
    @Schema(description = "Identificador único do dispositivo", example = "5A9F8B12-3C4D...")
    private String deviceId;

    @Schema(description = "Modelo do dispositivo", example = "iPhone 13 Pro")
    private String deviceModel;

    @Schema(description = "Plataforma do dispositivo", example = "iOS")
    private String platform;
}
