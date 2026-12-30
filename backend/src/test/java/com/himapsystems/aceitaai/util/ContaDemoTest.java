package com.himapsystems.aceitaai.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContaDemoTest {

    @Test
    void reconheceContasDaDemonstracao() {
        assertTrue(ContaDemo.ehDemo(ContaDemo.novoEmail()));
        assertTrue(ContaDemo.ehDemo(" Alguem@DEMO.aceita.ai "));
    }

    @Test
    void naoConfundeContaReal() {
        assertFalse(ContaDemo.ehDemo("alguem@gmail.com"));
        assertFalse(ContaDemo.ehDemo("demo.aceita.ai@gmail.com"));
        assertFalse(ContaDemo.ehDemo(null));
    }

    @Test
    void cadaVisitanteTemUmEmailDiferente() {
        assertNotEquals(ContaDemo.novoEmail(), ContaDemo.novoEmail());
    }
}
