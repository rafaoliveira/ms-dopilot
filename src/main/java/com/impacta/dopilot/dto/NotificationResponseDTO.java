package com.impacta.dopilot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponseDTO {
    private Long id;
    private String title;
    private String message;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
    private Long taskId;
    private String taskTitle;
    private boolean read;
}
