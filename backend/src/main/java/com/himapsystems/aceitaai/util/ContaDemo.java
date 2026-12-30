package com.himapsystems.aceitaai.util;

import java.util.UUID;

/** Contas temporarias da demonstracao publica. O dominio reservado e o que as separa das contas reais. */
public final class ContaDemo {

    public static final String DOMINIO = "@demo.aceita.ai";

    /** Logo de exemplo. O site serve de frontend/public e o PDF usa a copia em src/main/resources. */
    public static final String LOGO = "/logo-demo.png";

    private ContaDemo() {
    }

    public static String novoEmail() {
        return "visitante-" + UUID.randomUUID() + DOMINIO;
    }

    public static boolean ehDemo(String email) {
        return email != null && email.trim().toLowerCase().endsWith(DOMINIO);
    }
}
