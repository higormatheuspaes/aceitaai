package com.himapsystems.aceitaai.util;

/**
 * Texto que acompanha o link do orcamento no WhatsApp. O autonomo pode personalizar usando as variaveis
 * {cliente}, {negocio} e {link}; sem personalizacao vale o texto padrao.
 */
public final class MensagemWhatsapp {

    public static final String PADRAO = "Olá, {cliente}! Segue o orçamento de {negocio}: {link}";
    public static final int TAMANHO_MAXIMO = 1000;

    private MensagemWhatsapp() {
    }

    /** Devolve o texto limpo, ou null quando vazio (usa o padrao). Exige {link}: sem ele o cliente nao recebe o orcamento. */
    public static String normalizar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpo = texto.trim();
        if (!limpo.contains("{link}")) {
            throw new IllegalArgumentException("A mensagem precisa ter {link}, senão o cliente não recebe o orçamento");
        }
        return limpo;
    }
}
