package com.himapsystems.aceitaai.service;

import com.himapsystems.aceitaai.exception.ServicoIndisponivelException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Envia e-mails transacionais via Resend. Quem monta o assunto e o HTML e quem chama (VerificacaoService);
 * esta classe so cuida do transporte, no mesmo espirito do ArmazenamentoLogo para a logo.
 */
@Component
public class EmailService {

    private final String apiKey;
    private final String remetente;
    private final RestClient http;

    public EmailService(
            @Value("${resend.api-key:}") String apiKey,
            @Value("${resend.remetente:Aceita.ai <onboarding@resend.dev>}") String remetente
    ) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.remetente = remetente;

        HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(cliente);
        fabrica.setReadTimeout(Duration.ofSeconds(8));
        this.http = RestClient.builder().requestFactory(fabrica).build();
    }

    public boolean configurado() {
        return !apiKey.isEmpty();
    }

    public void enviar(String destinatarioEmail, String assunto, String html) {
        if (!configurado()) {
            throw new ServicoIndisponivelException("O envio de e-mail ainda não está configurado neste ambiente");
        }
        try {
            http.post()
                    .uri(URI.create("https://api.resend.com/emails"))
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "from", remetente,
                            "to", List.of(destinatarioEmail),
                            "subject", assunto,
                            "html", html
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServicoIndisponivelException("Não foi possível enviar o e-mail agora. Tente novamente", e);
        }
    }
}
