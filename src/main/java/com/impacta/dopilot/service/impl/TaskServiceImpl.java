package com.impacta.dopilot.service.impl;

import com.impacta.dopilot.dto.PageDTO;
import com.impacta.dopilot.dto.TaskRequestDTO;
import com.impacta.dopilot.dto.TaskResponseDTO;
import com.impacta.dopilot.dto.TaskStatusDTO;
import com.impacta.dopilot.exception.DuplicateTaskException;
import com.impacta.dopilot.mapper.TaskMapper;
import com.impacta.dopilot.model.Task;
import com.impacta.dopilot.model.TaskStatus;
import com.impacta.dopilot.repository.TaskRepository;
import com.impacta.dopilot.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    public PageDTO<TaskResponseDTO> getAllTasksByUserId(String userId, Pageable pageable, String sortBy, String direction) {
        Page<TaskResponseDTO> page = taskRepository.findByUserId(userId, pageable)
                .map(TaskMapper::toDto);
        return PageDTO.fromPage(page, sortBy, direction);
    }

    @Override
    public PageDTO<TaskResponseDTO> getTasksByUserIdAndStatus(String userId, TaskStatus status, Pageable pageable, String sortBy, String direction) {
        Page<TaskResponseDTO> page = taskRepository.findByUserIdAndStatus(userId, status, pageable)
                .map(TaskMapper::toDto);
        return PageDTO.fromPage(page, sortBy, direction);
    }

    @Override
    public TaskResponseDTO getTaskById(Long id, String userId) {
        return taskRepository.findByIdAndUserId(id, userId)
                .map(TaskMapper::toDto)
                .orElse(null);
    }

    @Override
    public TaskResponseDTO createTask(TaskRequestDTO taskRequestDTO, String userId) {

        // Verificar se já existe tarefa com o mesmo título para este usuário
        if (taskRepository.existsByTitleAndUserId(taskRequestDTO.getTitle(), userId)) {
            throw new DuplicateTaskException("Já existe uma tarefa com o título '" + taskRequestDTO.getTitle() + "' para este usuário");
        }

        Task task = TaskMapper.toEntity(taskRequestDTO);
        task.setUserId(userId);
        task.setCreatedAt(LocalDateTime.now());
        task.setStatus(TaskStatus.PENDING);

        Task savedTask = taskRepository.save(task);
        return TaskMapper.toDto(savedTask);
    }

    @Override
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO taskRequestDTO, String userId) {
        // Verificar se a tarefa existe e pertence ao usuário
        Task existingTask = taskRepository.findByIdAndUserId(id, userId)
                .orElse(null);

        if (existingTask == null) {
            return null;
        }

        // Verificar se já existe outra tarefa com o mesmo título para este usuário
        if (!existingTask.getTitle().equals(taskRequestDTO.getTitle()) &&
            taskRepository.existsByTitleAndUserIdAndIdNot(taskRequestDTO.getTitle(), userId, id)) {
            throw new DuplicateTaskException("Já existe uma tarefa com o título '" + taskRequestDTO.getTitle() + "' para este usuário");
        }

        // Atualizar os campos da tarefa usando o mapper
        TaskMapper.updateEntityFromDto(taskRequestDTO, existingTask);

        Task updatedTask = taskRepository.save(existingTask);
        return TaskMapper.toDto(updatedTask);
    }

    @Override
    public boolean deleteTask(Long id, String userId) {
        return taskRepository.findByIdAndUserId(id, userId)
                .map(task -> {
                    taskRepository.delete(task);
                    return true;
                })
                .orElse(false);
    }

    @Override
    public PageDTO<TaskResponseDTO> getTasksByUserIdAndStatusAndDateRange(String userId, TaskStatusDTO status,
                                                                      LocalDate startDate, LocalDate endDate, String title, Pageable pageable, String sortBy, String direction) {

        TaskStatus entityStatus = status != null ? TaskStatus.valueOf(status.name()) : null;

        // Usar Criteria API - muito mais simples e robusto
        Page<Task> taskPage = taskRepository.findTasksWithFilters(userId, entityStatus, startDate, endDate, title, pageable);

        Page<TaskResponseDTO> page = taskPage.map(TaskMapper::toDto);
        return PageDTO.fromPage(page, sortBy, direction);
    }

}
