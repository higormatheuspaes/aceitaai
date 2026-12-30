package com.himapsystems.aceitaai.service;

import com.himapsystems.aceitaai.exception.ServicoIndisponivelException;
import com.himapsystems.aceitaai.util.ContaDemo;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Simula o Supabase Storage com um servidor local para conferir o que o backend realmente envia. */
class ArmazenamentoLogoTest {

    private record Chamada(String metodo, String caminho, String apikey, String autorizacao, String tipo, byte[] corpo) {}

    private HttpServer servidor;
    private final List<Chamada> chamadas = new ArrayList<>();
    private final AtomicInteger status = new AtomicInteger(200);
    private byte[] respostaDoGet = new byte[]{1, 2, 3};

    private String url() {
        return "http://localhost:" + servidor.getAddress().getPort();
    }

    @BeforeEach
    void subirServidor() throws Exception {
        servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        servidor.createContext("/", troca -> {
            byte[] corpo = troca.getRequestBody().readAllBytes();
            chamadas.add(new Chamada(
                    troca.getRequestMethod(),
                    troca.getRequestURI().getPath(),
                    troca.getRequestHeaders().getFirst("apikey"),
                    troca.getRequestHeaders().getFirst("Authorization"),
                    troca.getRequestHeaders().getFirst("Content-Type"),
                    corpo));
            byte[] resposta = "GET".equals(troca.getRequestMethod()) ? respostaDoGet : "{}".getBytes();
            troca.sendResponseHeaders(status.get(), resposta.length);
            troca.getResponseBody().write(resposta);
            troca.close();
        });
        servidor.start();
    }

    @AfterEach
    void pararServidor() {
        servidor.stop(0);
    }

    @Test
    void enviaOPngParaOBucketComAChaveEDevolveAUrlPublica() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "chave-secreta", "logos");
        byte[] png = {9, 8, 7};

        String publica = armazenamento.enviar(42L, png);

        Chamada c = chamadas.get(0);
        assertEquals("POST", c.metodo());
        assertTrue(c.caminho().startsWith("/storage/v1/object/logos/logos/42/"));
        assertTrue(c.caminho().endsWith(".png"));
        assertEquals("chave-secreta", c.apikey());
        assertEquals("Bearer chave-secreta", c.autorizacao());
        assertEquals("image/png", c.tipo());
        assertArrayEquals(png, c.corpo());
        assertTrue(publica.startsWith(url() + "/storage/v1/object/public/logos/logos/42/"));
    }

    @Test
    void cadaEnvioGeraUmaUrlNova() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "k", "logos");

        assertFalse(armazenamento.enviar(1L, new byte[]{1}).equals(armazenamento.enviar(1L, new byte[]{1})));
    }

    @Test
    void semConfiguracaoAvisaQueNaoEstaDisponivel() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo("", "", "logos");

        assertFalse(armazenamento.configurado());
        assertThrows(ServicoIndisponivelException.class, () -> armazenamento.enviar(1L, new byte[]{1}));
        assertTrue(chamadas.isEmpty());
    }

    @Test
    void erroDoServicoViraServicoIndisponivel() {
        status.set(500);
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "k", "logos");

        assertThrows(ServicoIndisponivelException.class, () -> armazenamento.enviar(1L, new byte[]{1}));
    }

    @Test
    void removeSoArquivosDoProprioBucket() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "k", "logos");
        String publica = armazenamento.enviar(7L, new byte[]{1});
        chamadas.clear();

        armazenamento.remover("https://outro-site.com/qualquer.png");
        armazenamento.remover(null);
        assertTrue(chamadas.isEmpty());

        armazenamento.remover(publica);
        assertEquals(1, chamadas.size());
        assertEquals("DELETE", chamadas.get(0).metodo());
        assertTrue(chamadas.get(0).caminho().startsWith("/storage/v1/object/logos/logos/7/"));
    }

    @Test
    void falhaAoRemoverNaoQuebra() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "k", "logos");
        String publica = armazenamento.enviar(7L, new byte[]{1});
        status.set(500);

        armazenamento.remover(publica);
    }

    @Test
    void baixaUmaVezEUsaCacheDepois() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "k", "logos");
        String publica = url() + "/storage/v1/object/public/logos/logos/5/abc.png";

        assertArrayEquals(new byte[]{1, 2, 3}, armazenamento.baixar(publica));
        assertArrayEquals(new byte[]{1, 2, 3}, armazenamento.baixar(publica));

        assertEquals(1, chamadas.stream().filter(c -> c.metodo().equals("GET")).count());
    }

    @Test
    void naoBaixaDeOutroEndereco() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "k", "logos");

        assertNull(armazenamento.baixar("http://localhost:1/x.png"));
        assertNull(armazenamento.baixar(null));
        assertTrue(chamadas.isEmpty());
    }

    @Test
    void falhaAoBaixarDevolveNulo() {
        status.set(404);
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo(url(), "k", "logos");

        assertNull(armazenamento.baixar(url() + "/storage/v1/object/public/logos/logos/5/abc.png"));
    }

    @Test
    void logoDaDemonstracaoVemDoProprioProjeto() {
        ArmazenamentoLogo armazenamento = new ArmazenamentoLogo("", "", "logos");

        assertTrue(armazenamento.baixar(ContaDemo.LOGO).length > 500);
        assertTrue(chamadas.isEmpty());
    }
}
