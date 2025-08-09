package com.impacta.dopilot.dto;

/**
 * Enum que representa os possíveis status de uma tarefa na camada de apresentação.
 * Isso evita o vazamento da entidade Task para os controladores e DTOs.
 */
public enum TaskStatusDTO {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
