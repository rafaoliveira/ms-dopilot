package com.impacta.dopilot.repository;

import com.impacta.dopilot.model.Task;
import com.impacta.dopilot.model.TaskStatus;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>, TaskRepositoryCustom {
    Page<Task> findByUserId(String userId, Pageable pageable);
    Page<Task> findByUserIdAndStatus(String userId, TaskStatus status, Pageable pageable);

    // Método para verificar se existe tarefa com o mesmo título para o mesmo usuário
    boolean existsByTitleAndUserId(String title, String userId);
    
    // Método para verificar se existe outra tarefa com o mesmo título para o mesmo usuário (excluindo a tarefa atual)
    boolean existsByTitleAndUserIdAndIdNot(String title, String userId, Long id);
    
    Optional<Task> findByIdAndUserId(Long id, String userId);

    /**
     * Busca tarefas próximas do vencimento que ainda não foram notificadas ou que estão pendentes/em progresso
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :startTime AND :endTime " +
           "AND t.notifiedAt IS NULL " +
           "AND (t.status = :pendingStatus OR t.status = :inProgressStatus)")
    List<Task> findUpcomingTasks(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("pendingStatus") TaskStatus pendingStatus,
            @Param("inProgressStatus") TaskStatus inProgressStatus);

    /**
     * Versão simplificada para buscar tarefas atrasadas que nunca foram notificadas
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate < :currentTime " +
           "AND (t.status = :pendingStatus OR t.status = :inProgressStatus) " +
           "AND t.overdueNotifiedAt IS NULL")
    List<Task> findOverdueTasks(
            @Param("currentTime") LocalDateTime currentTime,
            @Param("pendingStatus") TaskStatus pendingStatus,
            @Param("inProgressStatus") TaskStatus inProgressStatus);


}
