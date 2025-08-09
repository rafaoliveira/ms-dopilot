package com.impacta.dopilot.exception;

import java.util.Map;

public class ValidationException extends DopilotException {

    private final Map<String, String> validationErrors;

    public ValidationException(Map<String, String> validationErrors) {
        super(ErrorCode.VALIDATION_ERROR);
        this.validationErrors = validationErrors;
    }

    public ValidationException(String message, Map<String, String> validationErrors) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.validationErrors = validationErrors;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }
}
