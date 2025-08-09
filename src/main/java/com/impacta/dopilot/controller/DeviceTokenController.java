package com.impacta.dopilot.controller;

import com.impacta.dopilot.dto.*;
import com.impacta.dopilot.model.DeviceToken;
import com.impacta.dopilot.service.MappingService;
import com.impacta.dopilot.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/device-tokens")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Device Tokens", description = "APIs para gerenciamento de tokens de dispositivos para notificações push")
public class DeviceTokenController {

    private final NotificationService notificationService;
    private final MappingService mappingService;

    @PostMapping
    @Operation(
        summary = "Registrar token de dispositivo",
        description = "Registra um novo token FCM para o dispositivo do usuário logado",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Token registrado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
        @ApiResponse(responseCode = "401", description = "Não autorizado",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public ResponseEntity<MessageResponseDTO> registerDeviceToken(
            Authentication authentication,
            @Valid @RequestBody DeviceTokenRequestDTO requestDTO) {

        String userId = authentication.getName();
        log.info("Registering device token for user: {}, device: {}", userId, requestDTO.getDeviceId());

        notificationService.registerDeviceToken(
                userId,
                requestDTO.getDeviceId(),
                requestDTO.getToken(),
                requestDTO.getDeviceModel(),
                requestDTO.getPlatform());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new MessageResponseDTO("Token de dispositivo registrado com sucesso"));
    }

    @DeleteMapping
    @Operation(
        summary = "Remover registro de token",
        description = "Remove o registro de um token FCM (quando o usuário faz logout, por exemplo)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token desativado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
        @ApiResponse(responseCode = "401", description = "Não autorizado",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public ResponseEntity<MessageResponseDTO> unregisterDeviceToken(
            @Valid @RequestBody TokenUnregisterRequestDTO requestDTO) {

        log.info("Unregistering device token: {}", requestDTO.getToken());

        notificationService.deactivateDeviceToken(requestDTO.getToken());

        return ResponseEntity.ok(MessageResponseDTO.builder()
                .message("Token desativado com sucesso")
                .build());
    }
}
