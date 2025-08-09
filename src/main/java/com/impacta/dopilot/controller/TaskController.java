package com.impacta.dopilot.controller;

import com.impacta.dopilot.dto.PageDTO;
import com.impacta.dopilot.dto.TaskRequestDTO;
import com.impacta.dopilot.dto.TaskResponseDTO;
import com.impacta.dopilot.dto.TaskStatusDTO;
import com.impacta.dopilot.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "APIs para gerenciamento de tarefas")
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    @Operation(summary = "Listar tarefas do usuário com filtros opcionais")
    public ResponseEntity<PageDTO<TaskResponseDTO>> getTasks(
            @AuthenticationPrincipal String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dueDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) TaskStatusDTO status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String title) {


        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        PageDTO<TaskResponseDTO> pageDTO = taskService.getTasksByUserIdAndStatusAndDateRange(userId, status, startDate, endDate, title, pageable, sortBy, direction);

        return ResponseEntity.ok(pageDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter uma tarefa específica pelo ID")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable Long id,
            @AuthenticationPrincipal String userId) {

        TaskResponseDTO task = taskService.getTaskById(id, userId);
        return ResponseEntity.ok(task);
    }

    @PostMapping
    @Operation(summary = "Criar uma nova tarefa")
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO taskRequestDTO,
            @AuthenticationPrincipal String userId) {

        TaskResponseDTO createdTask = taskService.createTask(taskRequestDTO, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma tarefa existente")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO taskRequestDTO,
            @AuthenticationPrincipal String userId) {

        TaskResponseDTO updatedTask = taskService.updateTask(id, taskRequestDTO, userId);
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir uma tarefa")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal String userId) {

        taskService.deleteTask(id, userId);
        return ResponseEntity.noContent().build();
    }
}
