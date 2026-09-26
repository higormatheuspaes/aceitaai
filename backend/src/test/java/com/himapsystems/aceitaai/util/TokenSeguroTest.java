package com.himapsystems.aceitaai.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenSeguroTest {

    private static final Pattern BASE64_URL_SAFE = Pattern.compile("^[A-Za-z0-9_-]+$");

    @Test
    void geraTokenSoComCaracteresSegurosParaUrl() {
        String token = TokenSeguro.gerar();

        assertTrue(BASE64_URL_SAFE.matcher(token).matches());
        assertTrue(token.length() >= 40);
    }

    @Test
    void cadaTokenGeradoEDiferente() {
        Set<String> gerados = new HashSet<>();
        for (int i = 0; i < 500; i++) {
            gerados.add(TokenSeguro.gerar());
        }
        assertEquals(500, gerados.size());
    }

    @Test
    void hashEDeterministicoParaOMesmoToken() {
        String token = TokenSeguro.gerar();
        assertEquals(TokenSeguro.hash(token), TokenSeguro.hash(token));
    }

    @Test
    void tokensDiferentesGeramHashesDiferentes() {
        assertNotEquals(TokenSeguro.hash("token-a"), TokenSeguro.hash("token-b"));
    }

    @Test
    void hashNaoExpoeOTokenOriginal() {
        String token = TokenSeguro.gerar();
        assertNotEquals(token, TokenSeguro.hash(token));
    }

    @Test
    void hashTemFormatoHexadecimalDeSha256() {
        String hash = TokenSeguro.hash("qualquer-coisa");
        assertEquals(64, hash.length());
        assertTrue(hash.matches("^[0-9a-f]{64}$"));
    }
}
