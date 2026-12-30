package com.himapsystems.aceitaai.service;

import com.himapsystems.aceitaai.domain.Autonomo;
import com.himapsystems.aceitaai.domain.Cliente;
import com.himapsystems.aceitaai.domain.TipoDecisao;
import com.himapsystems.aceitaai.dto.AuthResponse;
import com.himapsystems.aceitaai.dto.DecisaoRequest;
import com.himapsystems.aceitaai.dto.ItemOrcamentoRequest;
import com.himapsystems.aceitaai.dto.OrcamentoRequest;
import com.himapsystems.aceitaai.dto.OrcamentoResponse;
import com.himapsystems.aceitaai.exception.RecursoNaoEncontradoException;
import com.himapsystems.aceitaai.exception.ServicoIndisponivelException;
import com.himapsystems.aceitaai.repository.AutonomoRepository;
import com.himapsystems.aceitaai.repository.ClienteRepository;
import com.himapsystems.aceitaai.repository.DemoRepository;
import com.himapsystems.aceitaai.security.JwtService;
import com.himapsystems.aceitaai.security.OrigemRequisicao.Origem;
import com.himapsystems.aceitaai.util.ContaDemo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Demonstracao publica: cada visitante ganha uma conta so dele, com exemplos prontos, e ela e apagada depois
 * de 24 horas. Assim um visitante nunca ve o que o outro digitou.
 */
@Service
public class DemoService {

    static final int LIMITE_DE_CONTAS = 200;
    private static final int HORAS_DE_VIDA = 24;
    private static final Origem ORIGEM_EXEMPLO = new Origem("203.0.113.10", "Exemplo da demonstracao");

    private final boolean habilitada;
    private final AutonomoRepository autonomoRepository;
    private final ClienteRepository clienteRepository;
    private final DemoRepository demoRepository;
    private final OrcamentoService orcamentoService;
    private final AceiteService aceiteService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public DemoService(
            @Value("${app.demo-habilitada:false}") boolean habilitada,
            AutonomoRepository autonomoRepository,
            ClienteRepository clienteRepository,
            DemoRepository demoRepository,
            OrcamentoService orcamentoService,
            AceiteService aceiteService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.habilitada = habilitada;
        this.autonomoRepository = autonomoRepository;
        this.clienteRepository = clienteRepository;
        this.demoRepository = demoRepository;
        this.orcamentoService = orcamentoService;
        this.aceiteService = aceiteService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse entrar() {
        if (!habilitada) {
            throw new RecursoNaoEncontradoException("Demonstração indisponível");
        }
        apagarVencidas();
        if (demoRepository.contarContas("%" + ContaDemo.DOMINIO) >= LIMITE_DE_CONTAS) {
            throw new ServicoIndisponivelException("A demonstração está cheia agora. Tente novamente mais tarde");
        }

        Autonomo autonomo = autonomoRepository.save(Autonomo.builder()
                .nomeDono("Marcelo Andrade")
                .nomeNegocio("Marcelo Elétrica")
                .documento("12345678909")
                .whatsapp("47999990000")
                .cidade("Blumenau")
                .estado("SC")
                .email(ContaDemo.novoEmail())
                .senhaHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                .emailVerificado(true)
                .logoUrl(ContaDemo.LOGO)
                .build());
        criarExemplos(autonomo);

        String token = jwtService.gerarToken(autonomo.getId(), autonomo.getEmail(), autonomo.getNomeNegocio());
        return new AuthResponse(token, autonomo.getId(), autonomo.getNomeNegocio());
    }

    private void criarExemplos(Autonomo autonomo) {
        Cliente ana = cliente(autonomo, "Ana Souza", "47988880001");
        Cliente bruno = cliente(autonomo, "Bruno Lima", "47988880002");
        Cliente carla = cliente(autonomo, "Carla Mendes", "47988880003");

        OrcamentoResponse aceito = orcamento(autonomo, bruno,
                item("Troca do quadro de distribuição", 1, "850.00", "50.00"),
                item("Disjuntor bipolar 32A", 4, "40.00", null));
        responder(aceito, TipoDecisao.ACEITO, "Bruno Lima", "52998224725", null);

        OrcamentoResponse ajuste = orcamento(autonomo, carla,
                item("Instalação de luminárias", 8, "65.00", null));
        responder(ajuste, TipoDecisao.AJUSTE, "Carla Mendes", "11144477735", "Pode incluir as lâmpadas no valor?");

        orcamento(autonomo, ana,
                item("Instalação de chuveiro elétrico", 1, "180.00", null),
                item("Tomada nova com fiação", 3, "90.00", "20.00"));
    }

    private Cliente cliente(Autonomo autonomo, String nome, String whatsapp) {
        return clienteRepository.save(Cliente.builder().autonomo(autonomo).nome(nome).whatsapp(whatsapp).build());
    }

    private OrcamentoResponse orcamento(Autonomo autonomo, Cliente cliente, ItemOrcamentoRequest... itens) {
        return orcamentoService.criar(autonomo.getId(), new OrcamentoRequest(
                cliente.getId(), List.of(itens), 7, "Pix ou cartão em até 3x",
                "Demonstração: para responder como cliente, use o CPF de teste 111.444.777-35."));
    }

    private ItemOrcamentoRequest item(String descricao, int quantidade, String valor, String desconto) {
        return new ItemOrcamentoRequest(
                descricao, quantidade, new BigDecimal(valor), desconto == null ? null : new BigDecimal(desconto));
    }

    private void responder(OrcamentoResponse orcamento, TipoDecisao tipo, String nome, String cpf, String comentario) {
        aceiteService.decidir(orcamento.linkSlug(), new DecisaoRequest(tipo, nome, cpf, comentario), ORIGEM_EXEMPLO, null);
    }

    // Roda a cada entrada na demonstracao, entao nao precisa de tarefa agendada.
    private void apagarVencidas() {
        List<Long> vencidas = demoRepository.buscarVencidas(
                "%" + ContaDemo.DOMINIO, LocalDateTime.now().minusHours(HORAS_DE_VIDA));
        if (vencidas.isEmpty()) {
            return;
        }
        demoRepository.apagarAceites(vencidas);
        demoRepository.apagarItens(vencidas);
        demoRepository.apagarOrcamentos(vencidas);
        demoRepository.apagarClientes(vencidas);
        demoRepository.apagarContas(vencidas);
    }
}
