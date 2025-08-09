package com.impacta.dopilot.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    // Erros genéricos (4xx)
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "ERR-400", "Requisição inválida"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "ERR-401", "Não autorizado"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "ERR-403", "Acesso negado"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR-404", "Recurso não encontrado"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "ERR-405", "Método não permitido"),

    // Erros de validação
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "ERR-400-VAL", "Erro de validação"),

    // Erros de negócio
    DUPLICATE_TASK(HttpStatus.CONFLICT, "ERR-409-DUP-TASK", "Tarefa duplicada"),
    TASK_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR-404-TASK", "Tarefa não encontrada"),
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR-404-NOTIF", "Notificação não encontrada"),
    UNAUTHORIZED_ACCESS(HttpStatus.FORBIDDEN, "ERR-403-ACCESS", "Acesso não autorizado ao recurso"),

    // Erros de sistema (5xx)
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "ERR-500", "Erro interno do servidor"),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "ERR-503", "Serviço indisponível");

    private final HttpStatus httpStatus;
    private final String code;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String code, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
