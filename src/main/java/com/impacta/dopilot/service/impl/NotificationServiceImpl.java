package com.impacta.dopilot.service.impl;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.impacta.dopilot.dto.NotificationResponseDTO;
import com.impacta.dopilot.exception.DopilotException;
import com.impacta.dopilot.exception.ErrorCode;
import com.impacta.dopilot.exception.NotificationNotFoundException;
import com.impacta.dopilot.exception.UnauthorizedAccessException;
import com.impacta.dopilot.mapper.NotificationMapper;
import com.impacta.dopilot.model.DeviceToken;
import com.impacta.dopilot.model.Task;
import com.impacta.dopilot.repository.DeviceTokenRepository;
import com.impacta.dopilot.repository.NotificationRepository;
import com.impacta.dopilot.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final DeviceTokenRepository deviceTokenRepository;
    private final NotificationRepository notificationRepository;
    private final FirebaseMessaging firebaseMessaging;

    @Override
    @Transactional
    public void sendNotificationToUser(String userId, String title, String body, String clickAction) {
        List<DeviceToken> deviceTokens = deviceTokenRepository.findByUserIdAndActiveTrue(userId);

        if (deviceTokens.isEmpty()) {
            log.warn("No device tokens found for user: {}", userId);
            // Ainda armazena a notificação mesmo sem dispositivos
            saveNotificationToDatabase(userId, title, body, null);
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("clickAction", clickAction);

        boolean atLeastOneSuccess = false;
        Exception lastException = null;

        for (DeviceToken token : deviceTokens) {
            Message message = Message.builder()
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .putAllData(data)
                    .setToken(token.getToken())
                    .build();

            try {
                String messageId = firebaseMessaging.send(message);
                log.info("Successfully sent notification to user {}, message ID: {}", userId, messageId);
                atLeastOneSuccess = true;
            } catch (FirebaseMessagingException e) {
                log.error("Failed to send notification to device token {}: {}", token.getToken(), e.getMessage());
                lastException = e;

                // Se o erro for devido a token inválido ou não registrado, desative-o
                if (e.getMessagingErrorCode() != null &&
                        (e.getMessagingErrorCode().name().equals("UNREGISTERED") ||
                                e.getMessagingErrorCode().name().equals("INVALID_ARGUMENT"))) {
                    log.info("Deactivating invalid token: {}", token.getToken());
                    token.setActive(false);
                    token.setUpdatedAt(LocalDateTime.now());
                    deviceTokenRepository.save(token);
                }
            }
        }

        // Armazena a notificação no banco de dados mesmo se houver falha no envio
        saveNotificationToDatabase(userId, title, body, null);

        // Se nenhum envio foi bem-sucedido e houve pelo menos uma tentativa, lança exceção de aplicação
        if (!atLeastOneSuccess && lastException != null && !deviceTokens.isEmpty()) {
            throw new DopilotException(
                ErrorCode.SERVICE_UNAVAILABLE,
                "Não foi possível enviar notificação para nenhum dos dispositivos do usuário",
                lastException
            );
        }
    }

    @Override
    @Transactional
    public void sendTaskNotification(Task task, String title, String body, String clickAction) {
        List<DeviceToken> deviceTokens = deviceTokenRepository.findByUserIdAndActiveTrue(task.getUserId());

        if (deviceTokens.isEmpty()) {
            log.warn("No device tokens found for user: {}", task.getUserId());
            // Ainda armazena a notificação mesmo sem dispositivos
            saveNotificationToDatabase(task.getUserId(), title, body, task);
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("clickAction", clickAction);
        data.put("taskId", task.getId().toString());

        boolean atLeastOneSuccess = false;
        Exception lastException = null;

        for (DeviceToken token : deviceTokens) {
            Message message = Message.builder()
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .putAllData(data)
                    .setToken(token.getToken())
                    .build();

            try {
                String messageId = firebaseMessaging.send(message);
                log.info("Successfully sent task notification to user {}, message ID: {}", task.getUserId(), messageId);
                atLeastOneSuccess = true;
            } catch (FirebaseMessagingException e) {
                log.error("Failed to send task notification to device token {}: {}", token.getToken(), e.getMessage());
                lastException = e;

                // Se o erro for devido a token inválido ou não registrado, desative-o
                if (e.getMessagingErrorCode() != null &&
                    (e.getMessagingErrorCode().name().equals("UNREGISTERED") ||
                     e.getMessagingErrorCode().name().equals("INVALID_ARGUMENT"))) {
                    log.info("Deactivating invalid token: {}", token.getToken());
                    token.setActive(false);
                    token.setUpdatedAt(LocalDateTime.now());
                    deviceTokenRepository.save(token);
                }
            }
        }

        // Armazena a notificação no banco de dados
        saveNotificationToDatabase(task.getUserId(), title, body, task);

        // Se nenhum envio foi bem-sucedido e houve pelo menos uma tentativa, lança exceção de aplicação
        if (!atLeastOneSuccess && lastException != null && !deviceTokens.isEmpty()) {
            throw new DopilotException(
                ErrorCode.SERVICE_UNAVAILABLE,
                "Não foi possível enviar notificação para nenhum dos dispositivos do usuário",
                lastException
            );
        }
    }

    @Override
    public List<NotificationResponseDTO> getAllNotificationsForUser(String userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationResponseDTO> getUnreadNotificationsForUser(String userId) {
        return notificationRepository.findByUserIdAndReadOrderByCreatedAtDesc(userId, false)
                .stream()
                .map(NotificationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public long countUnreadNotifications(String userId) {
        return notificationRepository.countByUserIdAndRead(userId, false);
    }

    @Override
    @Transactional
    public NotificationResponseDTO markAsRead(Long notificationId, String userId) {
        com.impacta.dopilot.model.Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotificationNotFoundException("Notificação não encontrada com ID: " + notificationId));

        if (!notification.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("Usuário não tem permissão para acessar esta notificação");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification = notificationRepository.save(notification);
        }

        return NotificationMapper.toDto(notification);
    }

    @Override
    public void deleteNotification(Long notificationId, String userId) {
        com.impacta.dopilot.model.Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotificationNotFoundException("Notificação não encontrada com ID: " + notificationId));

        if (!notification.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("Usuário não tem permissão para excluir esta notificação");
        }

        notificationRepository.delete(notification);
    }

    @Override
    public void registerDeviceToken(String userId, String deviceId, String token, String deviceModel, String platform) {
        // Verificar se já existe um token para este dispositivo e usuário
        DeviceToken existingToken = deviceTokenRepository.findByDeviceIdAndUserId(deviceId, userId).orElse(null);

        if (existingToken != null) {
            // Atualizar token existente
            existingToken.setToken(token);
            existingToken.setActive(true);
            existingToken.setUpdatedAt(LocalDateTime.now());
            deviceTokenRepository.save(existingToken);
            log.info("Token atualizado para o dispositivo: {}", deviceId);
        } else {
            // Criar novo registro de token
            DeviceToken newToken = new DeviceToken();
            newToken.setUserId(userId);
            newToken.setDeviceId(deviceId);
            newToken.setToken(token);
            newToken.setDeviceModel(deviceModel);
            newToken.setPlatform(platform);
            newToken.setActive(true);
            newToken.setCreatedAt(LocalDateTime.now());
            deviceTokenRepository.save(newToken);
            log.info("Novo token registrado para o dispositivo: {}", deviceId);
        }
    }

    @Override
    public void deactivateDeviceToken(String token) {
        deviceTokenRepository.findByToken(token).ifPresent(deviceToken -> {
            deviceToken.setActive(false);
            deviceToken.setUpdatedAt(LocalDateTime.now());
            deviceTokenRepository.save(deviceToken);
            log.info("Token desativado: {}", token);
        });
    }

    @Override
    public void sendTestNotification(String deviceToken, String title, String body) {
        Message message = Message.builder()
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setToken(deviceToken)
                .build();

        try {
            String messageId = firebaseMessaging.send(message);
            log.info("Successfully sent test notification, message ID: {}", messageId);
        } catch (FirebaseMessagingException e) {
            log.error("Failed to send test notification: {}", e.getMessage());
            throw new DopilotException(
                ErrorCode.SERVICE_UNAVAILABLE,
                "Falha ao enviar notificação de teste: " + e.getMessage(),
                e
            );
        }
    }

    @Override
    @Transactional
    public void markAllNotificationsAsRead(String userId) {
        List<com.impacta.dopilot.model.Notification> unreadNotifications =
                notificationRepository.findByUserIdAndReadOrderByCreatedAtDesc(userId, false);

        if (!unreadNotifications.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            for (com.impacta.dopilot.model.Notification notification : unreadNotifications) {
                notification.setRead(true);
                notification.setReadAt(now);
            }
            notificationRepository.saveAll(unreadNotifications);
            log.info("Marked {} notifications as read for user {}", unreadNotifications.size(), userId);
        }
    }

    // Método auxiliar para salvar notificações no banco de dados
    private void saveNotificationToDatabase(String userId, String title, String body, Task task) {
        com.impacta.dopilot.model.Notification notification = new com.impacta.dopilot.model.Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(body); // A entidade usa message em vez de body
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);

        if (task != null) {
            notification.setTask(task); // A entidade tem uma relação com Task em vez de taskId
        }

        notificationRepository.save(notification);
    }
}
