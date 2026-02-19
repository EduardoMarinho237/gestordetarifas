package com.projetoras.gestordetarifas.infrastructure.exception;

import org.springframework.http.HttpStatus;

public class RecursoNaoEncontradoException extends ApiException {

    public RecursoNaoEncontradoException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }

    public RecursoNaoEncontradoException(String message, Throwable cause) {
        super(message, HttpStatus.NOT_FOUND, cause);
    }

    public RecursoNaoEncontradoException(String message, String errorCode) {
        super(message, HttpStatus.NOT_FOUND, errorCode);
    }

    public RecursoNaoEncontradoException(String message, String errorCode, Throwable cause) {
        super(message, HttpStatus.NOT_FOUND, errorCode, cause);
    }
}
