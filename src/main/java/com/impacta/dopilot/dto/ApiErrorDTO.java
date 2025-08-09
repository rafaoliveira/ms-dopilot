package com.impacta.dopilot.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.impacta.dopilot.exception.ErrorCode;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorDTO {

    private int status;
    private String code;
    private String message;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private Map<String, String> validationErrors;

    private String path;

    public static ApiErrorDTO fromErrorCode(ErrorCode errorCode) {
        return ApiErrorDTO.builder()
                .status(errorCode.getHttpStatus().value())
                .code(errorCode.getCode())
                .message(errorCode.getDefaultMessage())
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static ApiErrorDTO fromErrorCode(ErrorCode errorCode, String message) {
        return ApiErrorDTO.builder()
                .status(errorCode.getHttpStatus().value())
                .code(errorCode.getCode())
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static ApiErrorDTO fromErrorCode(ErrorCode errorCode, String message, Map<String, String> validationErrors) {
        return ApiErrorDTO.builder()
                .status(errorCode.getHttpStatus().value())
                .code(errorCode.getCode())
                .message(message)
                .timestamp(LocalDateTime.now())
                .validationErrors(validationErrors)
                .build();
    }

    public static ApiErrorDTO fromErrorCode(ErrorCode errorCode, String message, String path) {
        return ApiErrorDTO.builder()
                .status(errorCode.getHttpStatus().value())
                .code(errorCode.getCode())
                .message(message)
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }
}
