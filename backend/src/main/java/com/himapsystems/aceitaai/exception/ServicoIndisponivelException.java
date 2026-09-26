package com.himapsystems.aceitaai.exception;

/** Um servico externo de que dependemos (ex: armazenamento de imagens) nao esta configurado ou nao respondeu. */
public class ServicoIndisponivelException extends RuntimeException {
    public ServicoIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public ServicoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
