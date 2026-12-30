package com.himapsystems.aceitaai.service;

import com.himapsystems.aceitaai.exception.ServicoIndisponivelException;
import com.himapsystems.aceitaai.util.ContaDemo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda as logos no Supabase Storage (bucket publico). Quem escreve e sempre o backend, com a chave de servico,
 * que nunca sai daqui: o navegador so le a URL publica da imagem.
 */
@Component
public class ArmazenamentoLogo {

    private static final Logger log = LoggerFactory.getLogger(ArmazenamentoLogo.class);
    private static final int LIMITE_CACHE = 100;

    private final String urlBase;
    private final String chave;
    private final String bucket;
    private final RestClient http;

    // A URL de cada logo tem um id novo a cada envio (o conteudo nunca muda), entao o cache nunca fica velho.
    private final Map<String, byte[]> cache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
            return size() > LIMITE_CACHE;
        }
    };

    public ArmazenamentoLogo(
            @Value("${supabase.url:}") String url,
            @Value("${supabase.service-key:}") String chave,
            @Value("${supabase.bucket:logos}") String bucket
    ) {
        this.urlBase = url == null ? "" : url.trim().replaceAll("/+$", "");
        this.chave = chave == null ? "" : chave.trim();
        this.bucket = bucket;

        HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(cliente);
        fabrica.setReadTimeout(Duration.ofSeconds(8));
        this.http = RestClient.builder().requestFactory(fabrica).build();
    }

    public boolean configurado() {
        return !urlBase.isEmpty() && !chave.isEmpty();
    }

    /** Envia o PNG e devolve a URL publica. */
    public String enviar(Long autonomoId, byte[] png) {
        if (!configurado()) {
            throw new ServicoIndisponivelException("O envio de logo ainda não está configurado neste ambiente");
        }

        String caminho = "logos/" + autonomoId + "/" + UUID.randomUUID() + ".png";
        try {
            http.post()
                    .uri(URI.create(urlBase + "/storage/v1/object/" + bucket + "/" + caminho))
                    .header("apikey", chave)
                    .header("Authorization", "Bearer " + chave)
                    .contentType(MediaType.IMAGE_PNG)
                    .body(png)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServicoIndisponivelException("Não foi possível salvar a logo agora. Tente novamente", e);
        }
        return prefixoPublico() + caminho;
    }

    /** Apaga a logo antiga; se falhar, so registra (sobra um arquivo orfao, sem impacto para o usuario). */
    public void remover(String urlPublica) {
        if (!configurado() || !ehNossa(urlPublica)) {
            return;
        }
        String caminho = urlPublica.substring(prefixoPublico().length());
        try {
            http.delete()
                    .uri(URI.create(urlBase + "/storage/v1/object/" + bucket + "/" + caminho))
                    .header("apikey", chave)
                    .header("Authorization", "Bearer " + chave)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("Nao foi possivel apagar a logo antiga {}: {}", caminho, e.getMessage());
        }
        synchronized (cache) {
            cache.remove(urlPublica);
        }
    }

    /** Baixa a logo para embutir no PDF. Devolve null se nao der: o comprovante sai sem logo em vez de falhar. */
    public byte[] baixar(String urlPublica) {
        if (ContaDemo.LOGO.equals(urlPublica)) {
            return lerLogoDaDemo();
        }
        if (!ehNossa(urlPublica)) {
            return null;
        }
        synchronized (cache) {
            byte[] guardada = cache.get(urlPublica);
            if (guardada != null) {
                return guardada;
            }
        }
        try {
            byte[] bytes = http.get().uri(URI.create(urlPublica)).retrieve().body(byte[].class);
            if (bytes != null && bytes.length > 0) {
                synchronized (cache) {
                    cache.put(urlPublica, bytes);
                }
            }
            return bytes;
        } catch (RestClientException e) {
            log.warn("Nao foi possivel baixar a logo para o PDF: {}", e.getMessage());
            return null;
        }
    }

    private byte[] lerLogoDaDemo() {
        try (InputStream arquivo = ArmazenamentoLogo.class.getResourceAsStream(ContaDemo.LOGO)) {
            return arquivo == null ? null : arquivo.readAllBytes();
        } catch (IOException e) {
            return null;
        }
    }

    // So mexemos em URLs do nosso proprio bucket, mesmo que o valor guardado no banco seja alterado por engano.
    private boolean ehNossa(String url) {
        return url != null && configurado() && url.startsWith(prefixoPublico());
    }

    private String prefixoPublico() {
        return urlBase + "/storage/v1/object/public/" + bucket + "/";
    }
}
