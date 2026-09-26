package com.himapsystems.aceitaai.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MensagemWhatsappTest {

    @Test
    void vazioOuEmBrancoUsaOPadrao() {
        assertNull(MensagemWhatsapp.normalizar(null));
        assertNull(MensagemWhatsapp.normalizar(""));
        assertNull(MensagemWhatsapp.normalizar("   "));
    }

    @Test
    void exigeOLinkNoTexto() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> MensagemWhatsapp.normalizar("Oi {cliente}, segue o orçamento"));
        assertTrue(erro.getMessage().contains("{link}"));
    }

    @Test
    void limpaEspacosNasPontas() {
        assertEquals("Oi! {link}", MensagemWhatsapp.normalizar("  Oi! {link}  "));
    }

    @Test
    void oPadraoTemAsTresVariaveis() {
        assertTrue(MensagemWhatsapp.PADRAO.contains("{cliente}"));
        assertTrue(MensagemWhatsapp.PADRAO.contains("{negocio}"));
        assertTrue(MensagemWhatsapp.PADRAO.contains("{link}"));
    }
}
