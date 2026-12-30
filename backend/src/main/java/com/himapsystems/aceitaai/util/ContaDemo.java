package com.himapsystems.aceitaai.util;

import java.util.UUID;

/** Contas temporarias da demonstracao publica. O dominio reservado e o que as separa das contas reais. */
public final class ContaDemo {

    public static final String DOMINIO = "@demo.aceita.ai";

    private ContaDemo() {
    }

    public static String novoEmail() {
        return "visitante-" + UUID.randomUUID() + DOMINIO;
    }

    public static boolean ehDemo(String email) {
        return email != null && email.trim().toLowerCase().endsWith(DOMINIO);
    }
}
