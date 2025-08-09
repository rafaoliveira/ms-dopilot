package com.impacta.dopilot.exception;

public class ResourceNotFoundException extends DopilotException {

    public ResourceNotFoundException() {
        super(ErrorCode.RESOURCE_NOT_FOUND);
    }

    public ResourceNotFoundException(String message) {
        super(ErrorCode.RESOURCE_NOT_FOUND, message);
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCode.RESOURCE_NOT_FOUND,
              String.format("%s não encontrado com %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
