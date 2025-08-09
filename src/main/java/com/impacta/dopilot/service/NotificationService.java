package com.impacta.dopilot.service;

import com.impacta.dopilot.dto.NotificationResponseDTO;
import com.impacta.dopilot.model.Task;

import java.util.List;

/**
 * Interface para o serviço de notificações
 */
public interface NotificationService {

    /**
     * Envia notificação push para um usuário específico e armazena a notificação no banco
     */
    void sendNotificationToUser(String userId, String title, String body, String clickAction);

    /**
     * Envia notificação relacionada a uma tarefa e armazena no banco
     */
    void sendTaskNotification(Task task, String title, String body, String clickAction);

    /**
     * Busca todas as notificações de um usuário
     */
    List<NotificationResponseDTO> getAllNotificationsForUser(String userId);

    /**
     * Busca notificações não lidas de um usuário
     */
    List<NotificationResponseDTO> getUnreadNotificationsForUser(String userId);

    /**
     * Retorna a contagem de notificações não lidas de um usuário
     */
    long countUnreadNotifications(String userId);

    /**
     * Marca uma notificação como lida
     */
    NotificationResponseDTO markAsRead(Long notificationId, String userId);

    /**
     * Marca todas as notificações de um usuário como lidas
     */
    void markAllNotificationsAsRead(String userId);

    /**
     * Envia uma notificação de teste para um dispositivo
     */
    void sendTestNotification(String deviceToken, String title, String body);

    /**
     * Registra um token de dispositivo para um usuário
     */
    void registerDeviceToken(String userId, String deviceId, String token, String deviceModel, String platform);

    /**
     * Desativa um token de dispositivo
     */
    void deactivateDeviceToken(String token);

    /**
     * Exclui uma notificação
     */
    void deleteNotification(Long notificationId, String userId);
}
