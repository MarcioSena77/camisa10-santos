package com.camisa10.santos.admin.model;

import org.springframework.http.HttpStatus;

public class OperacaoAdminException extends RuntimeException {

    private final HttpStatus status;

    public OperacaoAdminException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static OperacaoAdminException naoEncontrado(String mensagem) {
        return new OperacaoAdminException(HttpStatus.NOT_FOUND, mensagem);
    }

    public static OperacaoAdminException validacao(String mensagem) {
        return new OperacaoAdminException(HttpStatus.BAD_REQUEST, mensagem);
    }

    public static OperacaoAdminException conflito(String mensagem) {
        return new OperacaoAdminException(HttpStatus.CONFLICT, mensagem);
    }
}
