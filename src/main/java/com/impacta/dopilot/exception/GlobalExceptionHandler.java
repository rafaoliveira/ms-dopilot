package com.impacta.dopilot.exception;

import com.impacta.dopilot.dto.ApiErrorDTO;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(DopilotException.class)
    public ResponseEntity<ApiErrorDTO> handleDopilotException(DopilotException ex, HttpServletRequest request) {
        ApiErrorDTO errorDTO = ApiErrorDTO.fromErrorCode(
                ex.getErrorCode(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorDTO, ex.getErrorCode().getHttpStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiErrorDTO errorDTO = ApiErrorDTO.fromErrorCode(
                ErrorCode.VALIDATION_ERROR,
                "Erro de validação nos dados enviados",
                errors
        );
        errorDTO.setPath(request.getRequestURI());

        return new ResponseEntity<>(errorDTO, ErrorCode.VALIDATION_ERROR.getHttpStatus());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleEntityNotFoundException(
            EntityNotFoundException ex, HttpServletRequest request) {

        ApiErrorDTO errorDTO = ApiErrorDTO.fromErrorCode(
                ErrorCode.RESOURCE_NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );

        return new ResponseEntity<>(errorDTO, ErrorCode.RESOURCE_NOT_FOUND.getHttpStatus());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDTO> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String message = String.format("O parâmetro '%s' recebeu o valor '%s' que é de um tipo inválido. " +
                "O tipo esperado é '%s'", ex.getName(), ex.getValue(), ex.getRequiredType().getSimpleName());

        ApiErrorDTO errorDTO = ApiErrorDTO.fromErrorCode(
                ErrorCode.BAD_REQUEST,
                message,
                request.getRequestURI()
        );

        return new ResponseEntity<>(errorDTO, ErrorCode.BAD_REQUEST.getHttpStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleGenericException(Exception ex, HttpServletRequest request) {
        // LOG DO ERRO REAL - IMPORTANTE!
        log.error("Erro interno não tratado: {}", ex.getMessage(), ex);

        ApiErrorDTO errorDTO = ApiErrorDTO.fromErrorCode(
                ErrorCode.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno no servidor: " + ex.getMessage(), // Incluindo a mensagem real
                request.getRequestURI()
        );

        return new ResponseEntity<>(errorDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
