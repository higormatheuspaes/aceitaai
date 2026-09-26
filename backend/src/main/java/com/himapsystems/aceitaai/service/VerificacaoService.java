package com.himapsystems.aceitaai.service;

import com.himapsystems.aceitaai.domain.Autonomo;
import com.himapsystems.aceitaai.domain.TipoToken;
import com.himapsystems.aceitaai.domain.TokenAutonomo;
import com.himapsystems.aceitaai.dto.AuthResponse;
import com.himapsystems.aceitaai.dto.MensagemResponse;
import com.himapsystems.aceitaai.exception.ServicoIndisponivelException;
import com.himapsystems.aceitaai.exception.TokenInvalidoException;
import com.himapsystems.aceitaai.repository.AutonomoRepository;
import com.himapsystems.aceitaai.repository.TokenAutonomoRepository;
import com.himapsystems.aceitaai.security.JwtService;
import com.himapsystems.aceitaai.util.TokenSeguro;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.BiFunction;

/**
 * Confirmar e-mail e redefinir senha, os dois por link de uso unico enviado por e-mail. As duas jornadas
 * compartilham a mesma mecanica de token (gerar, guardar so o hash, expirar, usar uma vez so).
 */
@Service
public class VerificacaoService {

    private static final Logger log = LoggerFactory.getLogger(VerificacaoService.class);

    private static final Duration VALIDADE_VERIFICACAO = Duration.ofHours(48);
    private static final Duration VALIDADE_REDEFINICAO = Duration.ofHours(1);
    // Evita reenvio em sequencia por clique duplo ou usuario impaciente atualizando a pagina.
    private static final Duration INTERVALO_MINIMO_REENVIO = Duration.ofSeconds(60);

    private static final String MENSAGEM_REENVIO_VERIFICACAO =
            "Se esse e-mail tiver uma conta pendente de confirmação, enviamos um novo link.";
    private static final String MENSAGEM_ESQUECI_SENHA =
            "Se esse e-mail existir na plataforma, enviamos um link para redefinir a senha.";

    private final AutonomoRepository autonomoRepository;
    private final TokenAutonomoRepository tokenRepository;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final String frontendUrl;

    public VerificacaoService(
            AutonomoRepository autonomoRepository,
            TokenAutonomoRepository tokenRepository,
            EmailService emailService,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            @Value("${app.frontend-url:http://localhost:3000}") String frontendUrl
    ) {
        this.autonomoRepository = autonomoRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
    }

    /** Chamado logo apos o cadastro. Nao propaga falha de envio: a conta fica criada e da pra pedir reenvio. */
    @Transactional
    public void enviarEmailDeVerificacao(Autonomo autonomo) {
        try {
            criarTokenEEnviar(autonomo, TipoToken.VERIFICACAO_EMAIL, VALIDADE_VERIFICACAO,
                    this::emailVerificacaoHtml, "Confirme seu e-mail no Aceita.ai");
        } catch (ServicoIndisponivelException e) {
            log.warn("Falha ao enviar e-mail de verificacao no cadastro (autonomoId={}): {}",
                    autonomo.getId(), e.getMessage());
        }
    }

    /** Pedido explicito de reenvio: aqui a falha deve aparecer, quem chamou esta esperando o e-mail. */
    @Transactional
    public MensagemResponse reenviarVerificacao(String email) {
        autonomoRepository.findByEmail(email.trim()).ifPresent(autonomo -> {
            if (!autonomo.isEmailVerificado()) {
                criarTokenEEnviar(autonomo, TipoToken.VERIFICACAO_EMAIL, VALIDADE_VERIFICACAO,
                        this::emailVerificacaoHtml, "Confirme seu e-mail no Aceita.ai");
            }
        });
        // Mensagem sempre igual, exista ou nao a conta: assim ninguem descobre e-mails cadastrados so tentando.
        return new MensagemResponse(MENSAGEM_REENVIO_VERIFICACAO);
    }

    @Transactional
    public MensagemResponse esqueciSenha(String email) {
        autonomoRepository.findByEmail(email.trim()).ifPresent(autonomo ->
                criarTokenEEnviar(autonomo, TipoToken.REDEFINICAO_SENHA, VALIDADE_REDEFINICAO,
                        this::emailRedefinicaoHtml, "Redefinir sua senha no Aceita.ai"));
        return new MensagemResponse(MENSAGEM_ESQUECI_SENHA);
    }

    @Transactional
    public AuthResponse confirmarEmail(String tokenBruto) {
        TokenAutonomo token = validarToken(tokenBruto, TipoToken.VERIFICACAO_EMAIL);
        Autonomo autonomo = token.getAutonomo();
        autonomo.setEmailVerificado(true);
        token.setUsadoEm(LocalDateTime.now());
        return gerarSessao(autonomo);
    }

    @Transactional
    public AuthResponse redefinirSenha(String tokenBruto, String novaSenha) {
        TokenAutonomo token = validarToken(tokenBruto, TipoToken.REDEFINICAO_SENHA);
        Autonomo autonomo = token.getAutonomo();
        autonomo.setSenhaHash(passwordEncoder.encode(novaSenha));
        token.setUsadoEm(LocalDateTime.now());
        // Qualquer outro link de redefinicao pendente para essa conta para de funcionar.
        tokenRepository.deleteByAutonomoIdAndTipoAndUsadoEmIsNull(autonomo.getId(), TipoToken.REDEFINICAO_SENHA);
        return gerarSessao(autonomo);
    }

    private void criarTokenEEnviar(
            Autonomo autonomo,
            TipoToken tipo,
            Duration validade,
            BiFunction<Autonomo, String, String> montarHtml,
            String assunto
    ) {
        var ultimo = tokenRepository.findFirstByAutonomoIdAndTipoOrderByCriadoEmDesc(autonomo.getId(), tipo);
        if (ultimo.isPresent() && ultimo.get().getCriadoEm().isAfter(LocalDateTime.now().minus(INTERVALO_MINIMO_REENVIO))) {
            log.info("Pedido de {} ignorado (menos de {}s desde o ultimo) para autonomoId={}",
                    tipo, INTERVALO_MINIMO_REENVIO.toSeconds(), autonomo.getId());
            return;
        }
        // So o link mais recente deve funcionar; os anteriores (ainda nao usados) somem daqui pra frente.
        tokenRepository.deleteByAutonomoIdAndTipoAndUsadoEmIsNull(autonomo.getId(), tipo);

        String bruto = TokenSeguro.gerar();
        tokenRepository.save(TokenAutonomo.builder()
                .autonomo(autonomo)
                .tipo(tipo)
                .tokenHash(TokenSeguro.hash(bruto))
                .expiraEm(LocalDateTime.now().plus(validade))
                .build());

        String caminho = tipo == TipoToken.VERIFICACAO_EMAIL ? "/verificar-email?token=" : "/redefinir-senha?token=";
        String link = frontendUrl + caminho + bruto;

        if (!emailService.configurado()) {
            // Sem Resend configurado (comum em ambiente local): o link fica so no log, para testar na mao.
            log.warn("Envio de e-mail nao configurado. Link de {} para {}: {}", tipo, autonomo.getEmail(), link);
            return;
        }
        emailService.enviar(autonomo.getEmail(), assunto, montarHtml.apply(autonomo, link));
    }

    private TokenAutonomo validarToken(String tokenBruto, TipoToken tipo) {
        if (tokenBruto == null || tokenBruto.isBlank()) {
            throw new TokenInvalidoException("Este link não é válido. Peça um novo.");
        }
        TokenAutonomo token = tokenRepository.findByTokenHashAndTipo(TokenSeguro.hash(tokenBruto), tipo)
                .orElseThrow(() -> new TokenInvalidoException("Este link não é válido ou já foi usado. Peça um novo."));

        if (token.getUsadoEm() != null || token.getExpiraEm().isBefore(LocalDateTime.now())) {
            throw new TokenInvalidoException("Este link expirou ou já foi usado. Peça um novo.");
        }
        return token;
    }

    private AuthResponse gerarSessao(Autonomo autonomo) {
        String token = jwtService.gerarToken(autonomo.getId(), autonomo.getEmail(), autonomo.getNomeNegocio());
        return new AuthResponse(token, autonomo.getId(), autonomo.getNomeNegocio());
    }

    private String emailVerificacaoHtml(Autonomo autonomo, String link) {
        return modeloEmail(
                "Confirme seu e-mail",
                "Olá, " + escapeHtml(autonomo.getNomeDono()) + "! Falta só confirmar seu e-mail para acessar o "
                        + "Aceita.ai. Este link vale por 48 horas.",
                link,
                "Confirmar e-mail"
        );
    }

    private String emailRedefinicaoHtml(Autonomo autonomo, String link) {
        return modeloEmail(
                "Redefinir sua senha",
                "Recebemos um pedido para redefinir a senha da sua conta no Aceita.ai. Se não foi você, "
                        + "é só ignorar este e-mail. Este link vale por 1 hora.",
                link,
                "Redefinir senha"
        );
    }

    private String modeloEmail(String titulo, String corpo, String link, String textoBotao) {
        return """
                <div style="font-family:Arial,Helvetica,sans-serif;max-width:480px;margin:0 auto;padding:32px 24px;background:#f6f7f9">
                  <div style="font-family:Georgia,serif;font-weight:700;font-size:20px;color:#16233f;margin-bottom:24px">
                    Aceita<span style="color:#1d9a5c">.ai</span>
                  </div>
                  <div style="background:#ffffff;border-radius:10px;padding:28px;border:1px solid #e2e5eb">
                    <h1 style="font-size:17px;color:#1a1f2b;margin:0 0 12px">%s</h1>
                    <p style="font-size:14px;color:#3f4658;line-height:1.6;margin:0 0 22px">%s</p>
                    <a href="%s" style="display:inline-block;background:#16233f;color:#ffffff;text-decoration:none;font-weight:600;font-size:14px;padding:12px 22px;border-radius:8px">%s</a>
                    <p style="font-size:12px;color:#6b7280;margin:22px 0 0">Se o botão não funcionar, copie e cole este endereço no navegador:<br>%s</p>
                  </div>
                  <p style="font-size:11.5px;color:#9aa1b0;margin-top:20px">Aceita.ai — um produto Himap Systems.</p>
                </div>
                """.formatted(titulo, corpo, link, textoBotao, link);
    }

    // O nome do dono e digitado livremente pelo usuario e entra no HTML do e-mail: sem isso, alguem poderia
    // se cadastrar com um nome tipo "<img src=x onerror=...>" e injetar HTML no proprio e-mail que recebe.
    private String escapeHtml(String texto) {
        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
