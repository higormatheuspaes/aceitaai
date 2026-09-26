package com.himapsystems.aceitaai.util;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProcessadorLogoTest {

    private static byte[] imagem(int largura, int altura, String formato) throws Exception {
        BufferedImage img = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, largura, altura);
        g.dispose();
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        ImageIO.write(img, formato, saida);
        return saida.toByteArray();
    }

    private static BufferedImage ler(byte[] png) throws Exception {
        return ImageIO.read(new ByteArrayInputStream(png));
    }

    @Test
    void aceitaPngEDevolvePng() throws Exception {
        byte[] resultado = ProcessadorLogo.processar(imagem(200, 100, "png"));

        BufferedImage lida = ler(resultado);
        assertEquals(200, lida.getWidth());
        assertEquals(100, lida.getHeight());
        assertEquals((byte) 0x89, resultado[0]);
    }

    @Test
    void aceitaJpegEConverteParaPng() throws Exception {
        byte[] resultado = ProcessadorLogo.processar(imagem(120, 120, "jpg"));

        assertEquals("PNG", new String(resultado, 1, 3, StandardCharsets.US_ASCII));
        assertEquals(120, ler(resultado).getWidth());
    }

    @Test
    void reduzImagemGrandeMantendoProporcao() throws Exception {
        byte[] resultado = ProcessadorLogo.processar(imagem(1000, 500, "png"));

        BufferedImage lida = ler(resultado);
        assertEquals(ProcessadorLogo.LADO_MAXIMO_PX, lida.getWidth());
        assertEquals(ProcessadorLogo.LADO_MAXIMO_PX / 2, lida.getHeight());
    }

    @Test
    void naoAmpliaImagemPequena() throws Exception {
        BufferedImage lida = ler(ProcessadorLogo.processar(imagem(50, 30, "png")));

        assertEquals(50, lida.getWidth());
        assertEquals(30, lida.getHeight());
    }

    @Test
    void rejeitaArquivoQueNaoEImagem() {
        byte[] texto = "<svg xmlns='http://www.w3.org/2000/svg'><script>alert(1)</script></svg>"
                .getBytes(StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> ProcessadorLogo.processar(texto));
    }

    @Test
    void rejeitaGif() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> ProcessadorLogo.processar(imagem(20, 20, "gif")));
    }

    @Test
    void rejeitaPngCorrompidoComCabecalhoValido() {
        byte[] falso = new byte[64];
        byte[] cabecalho = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        System.arraycopy(cabecalho, 0, falso, 0, cabecalho.length);

        assertThrows(IllegalArgumentException.class, () -> ProcessadorLogo.processar(falso));
    }

    @Test
    void rejeitaVazioENulo() {
        assertThrows(IllegalArgumentException.class, () -> ProcessadorLogo.processar(new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> ProcessadorLogo.processar(null));
    }

    @Test
    void rejeitaArquivoAcimaDoLimite() {
        byte[] grande = new byte[ProcessadorLogo.TAMANHO_MAXIMO_BYTES + 1];

        IllegalArgumentException erro =
                assertThrows(IllegalArgumentException.class, () -> ProcessadorLogo.processar(grande));
        assertTrue(erro.getMessage().contains("1 MB"));
    }
}
