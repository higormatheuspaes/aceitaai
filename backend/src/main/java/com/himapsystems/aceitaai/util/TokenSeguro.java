package com.himapsystems.aceitaai.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Token de uso unico para os links de confirmar e-mail e redefinir senha. So o hash fica gravado no banco,
 * do mesmo jeito que uma senha: quem tiver acesso ao banco nao consegue reconstruir o link a partir dele.
 */
public final class TokenSeguro {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private TokenSeguro() {
    }

    public static String gerar() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String hash(String tokenBruto) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256").digest(tokenBruto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumo);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }
}
