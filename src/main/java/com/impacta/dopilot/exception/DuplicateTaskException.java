package com.impacta.dopilot.exception;

public class DuplicateTaskException extends DopilotException {

    public DuplicateTaskException() {
        super(ErrorCode.DUPLICATE_TASK);
    }

    public DuplicateTaskException(String message) {
        super(ErrorCode.DUPLICATE_TASK, message);
    }

    public DuplicateTaskException(String message, Throwable cause) {
        super(ErrorCode.DUPLICATE_TASK, message, cause);
    }
}
