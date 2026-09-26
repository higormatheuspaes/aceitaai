package com.himapsystems.aceitaai.exception;

/** Link de confirmar e-mail ou redefinir senha que nao existe, ja expirou ou ja foi usado. */
public class TokenInvalidoException extends RuntimeException {
    public TokenInvalidoException(String mensagem) {
        super(mensagem);
    }
}
