package com.projetoras.gestordetarifas.application.common.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private String path;
    private String code;
    private String error;
    private String message;
    private LocalDateTime timestamp;
    private Integer status;

    public static ErrorResponse of(String path, String code, String error, String message, Integer status) {
        return ErrorResponse.builder()
                .path(path)
                .code(code)
                .error(error)
                .message(message)
                .timestamp(LocalDateTime.now())
                .status(status)
                .build();
    }
}
