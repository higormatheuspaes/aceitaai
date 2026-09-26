package com.himapsystems.aceitaai.util;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Valida e normaliza a logo enviada. Em vez de guardar o arquivo do usuario como veio, decodifica a imagem,
 * reduz e grava de novo como PNG: isso descarta metadados e qualquer coisa escondida no arquivo, e garante
 * que so guardamos uma imagem de verdade e leve.
 */
public final class ProcessadorLogo {

    public static final int TAMANHO_MAXIMO_BYTES = 1024 * 1024;
    public static final int LADO_MAXIMO_PX = 400;

    // Protege contra imagens pequenas em bytes mas gigantes ao decodificar (memoria).
    private static final long PIXELS_MAXIMOS = 25_000_000L;

    private ProcessadorLogo() {
    }

    public static byte[] processar(byte[] original) {
        if (original == null || original.length == 0) {
            throw new IllegalArgumentException("Escolha uma imagem para a logo");
        }
        if (original.length > TAMANHO_MAXIMO_BYTES) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 1 MB");
        }
        if (!ehPngOuJpeg(original)) {
            throw new IllegalArgumentException("Use uma imagem PNG ou JPG");
        }

        BufferedImage imagem = decodificar(original);
        return codificarPng(reduzir(imagem));
    }

    private static boolean ehPngOuJpeg(byte[] b) {
        boolean png = b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A;
        boolean jpeg = b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
        return png || jpeg;
    }

    private static BufferedImage decodificar(byte[] bytes) {
        try (ImageInputStream entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> leitores = ImageIO.getImageReaders(entrada);
            if (!leitores.hasNext()) {
                throw new IllegalArgumentException("Não foi possível ler a imagem. Tente outro arquivo PNG ou JPG");
            }
            ImageReader leitor = leitores.next();
            try {
                leitor.setInput(entrada);
                long pixels = (long) leitor.getWidth(0) * leitor.getHeight(0);
                if (pixels > PIXELS_MAXIMOS) {
                    throw new IllegalArgumentException("A imagem tem dimensões grandes demais");
                }
                return leitor.read(0);
            } finally {
                leitor.dispose();
            }
        } catch (IOException | RuntimeException e) {
            if (e instanceof IllegalArgumentException iae) {
                throw iae;
            }
            throw new IllegalArgumentException("Não foi possível ler a imagem. Tente outro arquivo PNG ou JPG");
        }
    }

    private static BufferedImage reduzir(BufferedImage origem) {
        int maior = Math.max(origem.getWidth(), origem.getHeight());
        double escala = maior > LADO_MAXIMO_PX ? (double) LADO_MAXIMO_PX / maior : 1.0;
        int largura = Math.max(1, (int) Math.round(origem.getWidth() * escala));
        int altura = Math.max(1, (int) Math.round(origem.getHeight() * escala));

        BufferedImage saida = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = saida.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(origem, 0, 0, largura, altura, null);
        } finally {
            g.dispose();
        }
        return saida;
    }

    private static byte[] codificarPng(BufferedImage imagem) {
        try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            if (!ImageIO.write(imagem, "png", saida)) {
                throw new IllegalStateException("Escritor de PNG indisponível");
            }
            return saida.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível gravar a logo", e);
        }
    }
}
