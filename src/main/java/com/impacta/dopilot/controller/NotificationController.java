package com.impacta.dopilot.controller;

import com.impacta.dopilot.dto.*;
import com.impacta.dopilot.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "APIs para gerenciamento de notificações")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Listar todas as notificações do usuário autenticado")
    public ResponseEntity<List<NotificationResponseDTO>> getAllNotifications(@AuthenticationPrincipal String userId) {
        List<NotificationResponseDTO> notifications = notificationService.getAllNotificationsForUser(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread")
    @Operation(summary = "Listar notificações não lidas do usuário autenticado")
    public ResponseEntity<List<NotificationResponseDTO>> getUnreadNotifications(@AuthenticationPrincipal String userId) {
        List<NotificationResponseDTO> notifications = notificationService.getUnreadNotificationsForUser(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread/count")
    @Operation(summary = "Retornar contagem de notificações não lidas")
    public ResponseEntity<UnreadCountDTO> countUnreadNotifications(@AuthenticationPrincipal String userId) {
        long count = notificationService.countUnreadNotifications(userId);
        return ResponseEntity.ok(UnreadCountDTO.builder().unreadCount(count).build());
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Marcar uma notificação como lida")
    public ResponseEntity<NotificationResponseDTO> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal String userId,
            @RequestBody(required = false) NotificationUpdateDTO updateDTO) {
        NotificationResponseDTO notification = notificationService.markAsRead(id, userId);
        return ResponseEntity.ok(notification);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar uma notificação")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long id,
            @AuthenticationPrincipal String userId) {
        notificationService.deleteNotification(id, userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/test")
    @Operation(
        summary = "Testar notificação",
        description = "Envia uma notificação de teste para o usuário atual",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notificação enviada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
        @ApiResponse(responseCode = "503", description = "Serviço de notificação indisponível",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public ResponseEntity<MessageResponseDTO> testNotification(
            @AuthenticationPrincipal String userId,
            @RequestBody(required = false) TestNotificationRequestDTO requestDTO) {

        String title = requestDTO != null && requestDTO.getTitle() != null
                ? requestDTO.getTitle() : "Notificação de Teste";
        String body = requestDTO != null && requestDTO.getBody() != null
                ? requestDTO.getBody() : "Esta é uma notificação de teste do DOPilot";
        String clickAction = "OPEN_APP";

        log.info("Sending test notification to user: {}", userId);

        notificationService.sendNotificationToUser(userId, title, body, clickAction);

        return ResponseEntity.ok(MessageResponseDTO.builder()
                .message("Notificação de teste enviada")
                .build());
    }
}
