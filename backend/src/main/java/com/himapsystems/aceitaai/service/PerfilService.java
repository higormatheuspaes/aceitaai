package com.himapsystems.aceitaai.service;

import com.himapsystems.aceitaai.domain.Autonomo;
import com.himapsystems.aceitaai.dto.AuthResponse;
import com.himapsystems.aceitaai.dto.PerfilRequest;
import com.himapsystems.aceitaai.dto.PerfilResponse;
import com.himapsystems.aceitaai.exception.RecursoNaoEncontradoException;
import com.himapsystems.aceitaai.repository.AutonomoRepository;
import com.himapsystems.aceitaai.security.JwtService;
import com.himapsystems.aceitaai.util.ContaDemo;
import com.himapsystems.aceitaai.util.MensagemWhatsapp;
import com.himapsystems.aceitaai.util.ProcessadorLogo;
import org.springframework.stereotype.Service;

@Service
public class PerfilService {

    private final AutonomoRepository autonomoRepository;
    private final ArmazenamentoLogo armazenamentoLogo;
    private final JwtService jwtService;

    public PerfilService(
            AutonomoRepository autonomoRepository,
            ArmazenamentoLogo armazenamentoLogo,
            JwtService jwtService
    ) {
        this.autonomoRepository = autonomoRepository;
        this.armazenamentoLogo = armazenamentoLogo;
        this.jwtService = jwtService;
    }

    public PerfilResponse buscar(Long autonomoId) {
        return toResponse(carregar(autonomoId));
    }

    /** Devolve um token novo porque o nome do negocio vai dentro dele (e aparece no menu). */
    public AuthResponse atualizar(Long autonomoId, PerfilRequest request) {
        Autonomo autonomo = carregar(autonomoId);

        String whatsapp = request.whatsapp().trim();
        int digitos = whatsapp.replaceAll("\\D", "").length();
        if (digitos < 10 || digitos > 13) {
            throw new IllegalArgumentException("Informe um WhatsApp válido com DDD");
        }
        String mensagem = MensagemWhatsapp.normalizar(request.mensagemWhatsapp());

        autonomo.setNomeDono(request.nomeDono().trim());
        autonomo.setNomeNegocio(request.nomeNegocio().trim());
        autonomo.setWhatsapp(whatsapp);
        autonomo.setCep(vazioParaNulo(request.cep()));
        autonomo.setLogradouro(vazioParaNulo(request.logradouro()));
        autonomo.setNumero(vazioParaNulo(request.numero()));
        autonomo.setComplemento(vazioParaNulo(request.complemento()));
        autonomo.setBairro(vazioParaNulo(request.bairro()));
        autonomo.setCidade(vazioParaNulo(request.cidade()));
        String estado = vazioParaNulo(request.estado());
        autonomo.setEstado(estado == null ? null : estado.toUpperCase());
        autonomo.setMensagemWhatsapp(mensagem);

        Autonomo salvo = autonomoRepository.save(autonomo);
        String token = jwtService.gerarToken(salvo.getId(), salvo.getEmail(), salvo.getNomeNegocio());
        return new AuthResponse(token, salvo.getId(), salvo.getNomeNegocio());
    }

    // O envio ao armazenamento (HTTP) acontece fora de transacao para nao segurar conexao do banco esperando a rede.
    public PerfilResponse trocarLogo(Long autonomoId, byte[] arquivo) {
        Autonomo autonomo = carregar(autonomoId);
        if (ContaDemo.ehDemo(autonomo.getEmail())) {
            throw new IllegalArgumentException("O envio de logo fica desligado na demonstração");
        }
        byte[] png = ProcessadorLogo.processar(arquivo);

        String anterior = autonomo.getLogoUrl();
        autonomo.setLogoUrl(armazenamentoLogo.enviar(autonomoId, png));
        Autonomo salvo = autonomoRepository.save(autonomo);

        armazenamentoLogo.remover(anterior);
        return toResponse(salvo);
    }

    public PerfilResponse removerLogo(Long autonomoId) {
        Autonomo autonomo = carregar(autonomoId);

        String anterior = autonomo.getLogoUrl();
        autonomo.setLogoUrl(null);
        Autonomo salvo = autonomoRepository.save(autonomo);

        armazenamentoLogo.remover(anterior);
        return toResponse(salvo);
    }

    private Autonomo carregar(Long autonomoId) {
        return autonomoRepository.findById(autonomoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta nao encontrada"));
    }

    private PerfilResponse toResponse(Autonomo autonomo) {
        return new PerfilResponse(
                autonomo.getNomeDono(),
                autonomo.getNomeNegocio(),
                autonomo.getDocumento(),
                autonomo.getWhatsapp(),
                autonomo.getEmail(),
                autonomo.getCep(),
                autonomo.getLogradouro(),
                autonomo.getNumero(),
                autonomo.getComplemento(),
                autonomo.getBairro(),
                autonomo.getCidade(),
                autonomo.getEstado(),
                autonomo.getLogoUrl(),
                autonomo.getMensagemWhatsapp() != null ? autonomo.getMensagemWhatsapp() : MensagemWhatsapp.PADRAO,
                MensagemWhatsapp.PADRAO,
                armazenamentoLogo.configurado()
        );
    }

    private String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
