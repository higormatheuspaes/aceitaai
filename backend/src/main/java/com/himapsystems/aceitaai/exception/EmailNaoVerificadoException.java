package com.himapsystems.aceitaai.exception;

public class EmailNaoVerificadoException extends RuntimeException {
    public EmailNaoVerificadoException(String mensagem) {
        super(mensagem);
    }
}
