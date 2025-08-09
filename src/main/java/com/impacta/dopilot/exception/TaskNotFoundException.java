package com.impacta.dopilot.exception;

public class TaskNotFoundException extends DopilotException {

    public TaskNotFoundException() {
        super(ErrorCode.TASK_NOT_FOUND);
    }

    public TaskNotFoundException(String message) {
        super(ErrorCode.TASK_NOT_FOUND, message);
    }

    public TaskNotFoundException(Long taskId) {
        super(ErrorCode.TASK_NOT_FOUND,
              String.format("Tarefa não encontrada com id: '%s'", taskId));
    }
}
