package com.impacta.dopilot.exception;

public class DopilotException extends RuntimeException {

    private final ErrorCode errorCode;

    public DopilotException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public DopilotException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DopilotException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
