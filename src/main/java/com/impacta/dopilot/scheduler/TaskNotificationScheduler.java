package com.impacta.dopilot.scheduler;

import com.impacta.dopilot.model.Task;
import com.impacta.dopilot.model.TaskStatus;
import com.impacta.dopilot.repository.TaskRepository;
import com.impacta.dopilot.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TaskNotificationScheduler {

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;

    /**
     * Método executado a cada minuto para verificar tarefas próximas do vencimento
     * e enviar notificações push para os usuários.
     */
    @Scheduled(fixedRate = 60000) // Executa a cada 1 minuto (60000 ms)
    public void checkTasksAndSendNotifications() {
        log.info("Running scheduled task notification check at: {}", LocalDateTime.now());

        // Busca tarefas que estão próximas do vencimento (entre agora e 15 minutos no futuro)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime fifteenMinutesFromNow = now.plus(15, ChronoUnit.MINUTES);

        log.info("taskRepository.findUpcomingTasks: {} {}", now, fifteenMinutesFromNow);

        List<Task> upcomingTasks = taskRepository.findUpcomingTasks(
                now,
                fifteenMinutesFromNow,
                TaskStatus.PENDING,
                TaskStatus.IN_PROGRESS
        );

        log.info("Found {} tasks with upcoming due dates", upcomingTasks.size());

        for (Task task : upcomingTasks) {
            if (task.getNotifiedAt() == null) {
                sendTaskNotification(task);

                // Atualiza o campo notifiedAt para evitar enviar múltiplas notificações
                task.setNotifiedAt(LocalDateTime.now());
                taskRepository.save(task);
            }
        }
    }

    /**
     * Método para verificar tarefas atrasadas e enviar notificações
     */
    @Scheduled(cron = "0 0 9 * * ?") // Executa todos os dias às 9h
    public void checkOverdueTasks() {
        log.info("Running overdue task notification check at: {}", LocalDateTime.now());

        LocalDateTime yesterday = LocalDateTime.now().minus(1, ChronoUnit.DAYS);

        List<Task> overdueTasks = taskRepository.findOverdueTasks(
                yesterday,
                TaskStatus.PENDING,
                TaskStatus.IN_PROGRESS
        );

        log.info("Found {} overdue tasks", overdueTasks.size());

        for (Task task : overdueTasks) {
            if (task.getOverdueNotifiedAt() == null) {
                sendOverdueTaskNotification(task);

                task.setOverdueNotifiedAt(LocalDateTime.now());
                taskRepository.save(task);
            }
        }
    }

    private void sendTaskNotification(Task task) {
        String title = "Lembrete de Tarefa";
        String body = String.format("Sua tarefa '%s' vence em breve!", task.getTitle());
        String clickAction = "OPEN_TASK_DETAILS";

        try {
            notificationService.sendTaskNotification(
                task,
                title,
                body,
                clickAction
            );
            log.info("Notification sent for task: {}", task.getId());
        } catch (Exception e) {
            log.error("Failed to send notification for task {}: {}", task.getId(), e.getMessage());
        }
    }

    private void sendOverdueTaskNotification(Task task) {
        String title = "Tarefa Atrasada";
        String body = String.format("Sua tarefa '%s' está atrasada!", task.getTitle());
        String clickAction = "OPEN_TASK_DETAILS";

        try {
            notificationService.sendTaskNotification(
                task,
                title,
                body,
                clickAction
            );
            log.info("Overdue notification sent for task: {}", task.getId());
        } catch (Exception e) {
            log.error("Failed to send overdue notification for task {}: {}", task.getId(), e.getMessage());
        }
    }
}
