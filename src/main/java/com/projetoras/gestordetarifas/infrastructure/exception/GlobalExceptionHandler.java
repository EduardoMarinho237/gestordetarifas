package com.projetoras.gestordetarifas.infrastructure.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.projetoras.gestordetarifas.application.common.response.ErrorResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex, WebRequest request) {
        log.error("API Exception: {}", ex.getMessage(), ex);

        ErrorResponse response = ErrorResponse.of(
            request.getDescription(false).replace("uri=", ""),
            ex.getErrorCode(),
            ex.getStatus().getReasonPhrase(),
            ex.getMessage(),
            ex.getStatus().value()
        );

        return new ResponseEntity<>(response, ex.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, WebRequest request) {
        log.error("Validation Exception: {}", ex.getMessage());

        // Concatenar todos os erros de campo em uma única mensagem
        StringBuilder errorMessage = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            if (errorMessage.length() > 0) {
                errorMessage.append(", ");
            }
            errorMessage.append(error.getField()).append(": ").append(error.getDefaultMessage());
        });

        ErrorResponse response = ErrorResponse.of(
            request.getDescription(false).replace("uri=", ""),
            "VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            errorMessage.toString(),
            HttpStatus.BAD_REQUEST.value()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<ErrorResponse> handleValidacaoException(ValidacaoException ex, WebRequest request) {
        log.error("Validation Exception: {}", ex.getMessage());
        
        ErrorResponse response = ErrorResponse.of(
            request.getDescription(false).replace("uri=", ""),
            "VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value()
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidFormatException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFormatException(InvalidFormatException ex, WebRequest request) {
        log.error("Invalid Format Exception: {}", ex.getMessage());

        String message = ex.getMessage();
        
        // Se for erro de enum, mostrar mensagem customizada
        if (ex.getTargetType() != null && ex.getTargetType().isEnum()) {
            message = String.format("Valor '%s' inválido para o campo. Valores aceitos: %s", 
                ex.getValue(), 
                java.util.Arrays.toString(ex.getTargetType().getEnumConstants()));
        }

        ErrorResponse response = ErrorResponse.of(
            request.getDescription(false).replace("uri=", ""),
            "VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            message,
            HttpStatus.BAD_REQUEST.value()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        log.error("Type Mismatch Exception: {}", ex.getMessage());

        ErrorResponse response = ErrorResponse.of(
            request.getDescription(false).replace("uri=", ""),
            "VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            "Dados de entrada inválidos",
            HttpStatus.BAD_REQUEST.value()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, WebRequest request) {
        log.error("Http Message Not Readable Exception: {}", ex.getMessage());

        String message = "Dados de entrada inválidos";
        
        // Verificar se é erro de enum inválido (nossa mensagem customizada)
        if (ex.getCause() instanceof InvalidFormatException) {
            InvalidFormatException invalidEx = (InvalidFormatException) ex.getCause();
            message = invalidEx.getMessage();
            // Remover informações técnicas extras
            if (message.contains("\n at [Source:")) {
                message = message.split("\n at \\[Source:")[0].trim();
            }
        } 
        // Verificar se a mensagem original contém nossa mensagem customizada
        else if (ex.getMessage() != null && ex.getMessage().contains("Valor '") && ex.getMessage().contains("inválido para o campo")) {
            message = ex.getMessage().replace("JSON parse error: ", "");
            // Remover informações técnicas extras
            if (message.contains("\n at [Source:")) {
                message = message.split("\n at \\[Source:")[0].trim();
            }
        }

        ErrorResponse response = ErrorResponse.of(
            request.getDescription(false).replace("uri=", ""),
            "VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            message,
            HttpStatus.BAD_REQUEST.value()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        log.error("Illegal Argument Exception: {}", ex.getMessage(), ex);
        
        String message = ex.getMessage();
        String code = "VALIDATION_ERROR";
        
        // Verificar se é erro de paginação para dar mensagem mais específica
        if (ex.getMessage() != null && ex.getMessage().contains("Offset deve ser maior ou igual a 0")) {
            message = "Offset deve ser maior ou igual a 0";
        } else if (ex.getMessage() != null && ex.getMessage().contains("Limite deve ser maior ou igual a 1")) {
            message = "Limite deve ser maior ou igual a 1";
        } else if (ex.getMessage() != null && ex.getMessage().contains("Offset must not be negative")) {
            message = "Offset não pode ser negativo";
        } else if (ex.getMessage() != null && ex.getMessage().contains("Page size must not be negative")) {
            message = "Limite não pode ser negativo";
        } else if (ex.getMessage() != null && ex.getMessage().contains("Offset excede o total de registros disponíveis")) {
            message = "Offset excede o total de registros disponíveis";
        } else if (ex.getMessage() != null && ex.getMessage().contains("Offset exceeds the total number of available records")) {
            message = "Offset excede o total de registros disponíveis";
        }

        ErrorResponse response = ErrorResponse.of(
            request.getDescription(false).replace("uri=", ""),
            code,
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            message,
            HttpStatus.BAD_REQUEST.value()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
