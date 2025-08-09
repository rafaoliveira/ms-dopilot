package com.impacta.dopilot.mapper;

import com.impacta.dopilot.dto.NotificationResponseDTO;
import com.impacta.dopilot.model.Notification;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Classe responsável por mapear entidades Notification para DTOs e vice-versa.
 */
public class NotificationMapper {

    /**
     * Converte uma entidade Notification para NotificationResponseDTO
     */
    public static NotificationResponseDTO toDto(Notification notification) {
        if (notification == null) {
            return null;
        }

        return NotificationResponseDTO.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .taskId(notification.getTask() != null ? notification.getTask().getId() : null)
                .taskTitle(notification.getTask() != null ? notification.getTask().getTitle() : null)
                .read(notification.isRead())
                .build();
    }

    /**
     * Converte uma lista de entidades Notification para lista de NotificationResponseDTO
     */
    public static List<NotificationResponseDTO> toDtoList(List<Notification> notifications) {
        if (notifications == null) {
            return null;
        }

        return notifications.stream()
                .map(NotificationMapper::toDto)
                .collect(Collectors.toList());
    }
}
