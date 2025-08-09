package com.impacta.dopilot.service;

import com.impacta.dopilot.dto.PageDTO;
import com.impacta.dopilot.dto.TaskRequestDTO;
import com.impacta.dopilot.dto.TaskResponseDTO;
import com.impacta.dopilot.dto.TaskStatusDTO;
import com.impacta.dopilot.model.TaskStatus;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/**
 * Interface que define os serviços relacionados a tarefas
 */
public interface TaskService {

    /**
     * Recupera todas as tarefas de um usuário
     */
    PageDTO<TaskResponseDTO> getAllTasksByUserId(String userId, Pageable pageable, String sortBy, String direction);

    /**
     * Recupera tarefas de um usuário com um status específico
     */
    PageDTO<TaskResponseDTO> getTasksByUserIdAndStatus(String userId, TaskStatus status, Pageable pageable, String sortBy, String direction);

    /**
     * Recupera uma tarefa específica pelo ID
     */
    TaskResponseDTO getTaskById(Long id, String userId);

    /**
     * Cria uma nova tarefa
     */
    TaskResponseDTO createTask(TaskRequestDTO taskRequestDTO, String userId);

    /**
     * Atualiza uma tarefa existente
     */
    TaskResponseDTO updateTask(Long id, TaskRequestDTO taskRequestDTO, String userId);

    /**
     * Exclui uma tarefa
     */
    boolean deleteTask(Long id, String userId);

    /**
     * Busca tarefas de um usuário com filtro por status e período de data
     */
    PageDTO<TaskResponseDTO> getTasksByUserIdAndStatusAndDateRange(String userId, TaskStatusDTO status,
                                                             LocalDate startDate, LocalDate endDate, String title, Pageable pageable, String sortBy, String direction);

}
