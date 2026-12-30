package com.himapsystems.aceitaai.service;

import com.himapsystems.aceitaai.controller.SaudeController;
import com.himapsystems.aceitaai.domain.StatusOrcamento;
import com.himapsystems.aceitaai.domain.TipoDecisao;
import com.himapsystems.aceitaai.dto.AuthResponse;
import com.himapsystems.aceitaai.dto.DecisaoRequest;
import com.himapsystems.aceitaai.dto.OrcamentoResumoResponse;
import com.himapsystems.aceitaai.repository.AutonomoRepository;
import com.himapsystems.aceitaai.security.OrigemRequisicao.Origem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Fluxo completo com banco de verdade. So roda no CI, para nunca mexer no banco configurado na sua maquina. */
@SpringBootTest(properties = "app.demo-habilitada=true")
@EnabledIfEnvironmentVariable(named = "CI", matches = "true")
class DemoServiceTest {

    @Autowired
    private DemoService demoService;
    @Autowired
    private OrcamentoService orcamentoService;
    @Autowired
    private AceiteService aceiteService;
    @Autowired
    private ComprovanteService comprovanteService;
    @Autowired
    private AutonomoRepository autonomoRepository;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private SaudeController saudeController;

    @Test
    void visitanteEntraAceitaEBaixaOComprovante() {
        AuthResponse conta = demoService.entrar();
        List<OrcamentoResumoResponse> orcamentos = orcamentoService.listar(conta.autonomoId(), 0, 10).conteudo();
        assertEquals(3, orcamentos.size());

        OrcamentoResumoResponse pendente = orcamentos.stream()
                .filter(o -> o.status() == StatusOrcamento.PENDENTE)
                .findFirst().orElseThrow();
        assertFalse(aceiteService.consultar(pendente.linkSlug(), conta.autonomoId()).visualizacaoDoDono());

        aceiteService.decidir(
                pendente.linkSlug(),
                new DecisaoRequest(TipoDecisao.ACEITO, "Ana Souza", "111.444.777-35", null),
                new Origem("127.0.0.1", "teste"),
                conta.autonomoId());

        assertEquals(StatusOrcamento.ACEITO,
                orcamentoService.buscar(conta.autonomoId(), pendente.id()).status());
        assertTrue(comprovanteService.doCliente(pendente.linkSlug()).conteudo().length > 1000);
    }

    @Test
    void saudeConsultaOBanco() {
        assertEquals("ok", saudeController.verificar().get("status"));
    }

    @Test
    void apagaSoAsContasDeDemonstracaoVencidas() {
        Long vencida = demoService.entrar().autonomoId();
        Long recente = demoService.entrar().autonomoId();
        jdbc.update("update autonomo set criado_em = now() - interval '2 days' where id = ?", vencida);

        demoService.entrar();

        assertFalse(autonomoRepository.existsById(vencida));
        assertTrue(autonomoRepository.existsById(recente));
    }
}
