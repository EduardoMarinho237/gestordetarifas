package com.projetoras.gestordetarifas.infrastructure.exception;

import org.springframework.http.HttpStatus;

public class ValidacaoException extends ApiException {

    public ValidacaoException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }

    public ValidacaoException(String message, Throwable cause) {
        super(message, HttpStatus.BAD_REQUEST, cause);
    }

    public ValidacaoException(String message, String errorCode) {
        super(message, HttpStatus.BAD_REQUEST, errorCode);
    }

    public ValidacaoException(String message, String errorCode, Throwable cause) {
        super(message, HttpStatus.BAD_REQUEST, errorCode, cause);
    }
}
