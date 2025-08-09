package com.impacta.dopilot.mapper;

import com.impacta.dopilot.dto.TaskRequestDTO;
import com.impacta.dopilot.dto.TaskResponseDTO;
import com.impacta.dopilot.dto.TaskStatusDTO;
import com.impacta.dopilot.dto.TaskCategoryDTO;
import com.impacta.dopilot.model.Task;
import com.impacta.dopilot.model.TaskStatus;
import com.impacta.dopilot.model.TaskCategory;

import java.time.LocalDateTime;

/**
 * Classe responsável por mapear entidades Task para DTOs e vice-versa.
 * Centraliza as conversões para evitar que elas sejam feitas nas classes de DTO.
 */
public class TaskMapper {

    /**
     * Converte uma entidade Task para um TaskResponseDTO
     */
    public static TaskResponseDTO toDto(Task task) {
        if (task == null) {
            return null;
        }

        return TaskResponseDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .createdAt(task.getCreatedAt())
                .completedAt(task.getCompletedAt())
                .dueDate(task.getDueDate())
                .status(convertEntityStatusToDto(task.getStatus()))
                .category(convertEntityCategoryToDto(task.getCategory()))
                .priority(task.getPriority())
                .build();
    }

    /**
     * Converte um TaskRequestDTO para uma entidade Task
     */
    public static Task toEntity(TaskRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setStatus(convertDtoStatusToEntity(dto.getStatus()));
        task.setCategory(convertDtoCategoryToEntity(dto.getCategory()));
        task.setPriority(dto.getPriority());
        return task;
    }

    /**
     * Atualiza uma entidade Task existente com dados de um TaskRequestDTO
     */
    public static void updateEntityFromDto(TaskRequestDTO dto, Task task) {
        if (dto == null || task == null) {
            return;
        }

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setStatus(convertDtoStatusToEntity(dto.getStatus()));
        task.setCategory(convertDtoCategoryToEntity(dto.getCategory()));
        task.setPriority(dto.getPriority());

        // Atualizar a data de conclusão se necessário
        if (dto.getStatus() == TaskStatusDTO.COMPLETED && task.getCompletedAt() == null) {
            task.setCompletedAt(LocalDateTime.now());
        } else if (dto.getStatus() != TaskStatusDTO.COMPLETED) {
            task.setCompletedAt(null);
        }
    }

    /**
     * Converte um TaskStatusDTO para TaskStatus
     */
    public static TaskStatus convertDtoStatusToEntity(TaskStatusDTO status) {
        return status != null ? TaskStatus.valueOf(status.name()) : null;
    }

    /**
     * Converte um TaskStatus para TaskStatusDTO
     */
    public static TaskStatusDTO convertEntityStatusToDto(TaskStatus status) {
        return status != null ? TaskStatusDTO.valueOf(status.name()) : null;
    }

    /**
     * Converte um TaskCategoryDTO para TaskCategory
     */
    public static TaskCategory convertDtoCategoryToEntity(TaskCategoryDTO category) {
        return category != null ? TaskCategory.valueOf(category.name()) : null;
    }

    /**
     * Converte um TaskCategory para TaskCategoryDTO
     */
    public static TaskCategoryDTO convertEntityCategoryToDto(TaskCategory category) {
        return category != null ? TaskCategoryDTO.valueOf(category.name()) : null;
    }
}
