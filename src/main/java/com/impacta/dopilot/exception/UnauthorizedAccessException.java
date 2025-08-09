package com.impacta.dopilot.exception;

public class UnauthorizedAccessException extends DopilotException {

    public UnauthorizedAccessException() {
        super(ErrorCode.UNAUTHORIZED_ACCESS);
    }

    public UnauthorizedAccessException(String message) {
        super(ErrorCode.UNAUTHORIZED_ACCESS, message);
    }

    public UnauthorizedAccessException(String resourceType, String resourceId, String userId) {
        super(ErrorCode.UNAUTHORIZED_ACCESS,
              String.format("Usuário '%s' não tem permissão para acessar %s com id: '%s'",
                            userId, resourceType, resourceId));
    }
}
