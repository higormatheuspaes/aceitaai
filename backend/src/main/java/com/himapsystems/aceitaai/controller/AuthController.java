package com.himapsystems.aceitaai.controller;

import com.himapsystems.aceitaai.dto.AuthResponse;
import com.himapsystems.aceitaai.dto.CadastroRequest;
import com.himapsystems.aceitaai.dto.EsqueciSenhaRequest;
import com.himapsystems.aceitaai.dto.LoginRequest;
import com.himapsystems.aceitaai.dto.MensagemResponse;
import com.himapsystems.aceitaai.dto.RedefinirSenhaRequest;
import com.himapsystems.aceitaai.dto.ReenviarVerificacaoRequest;
import com.himapsystems.aceitaai.service.AuthService;
import com.himapsystems.aceitaai.service.VerificacaoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final VerificacaoService verificacaoService;

    public AuthController(AuthService authService, VerificacaoService verificacaoService) {
        this.authService = authService;
        this.verificacaoService = verificacaoService;
    }

    @PostMapping("/cadastro")
    public MensagemResponse cadastrar(@Valid @RequestBody CadastroRequest request) {
        return authService.cadastrar(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/verificar-email")
    public AuthResponse verificarEmail(@RequestParam String token) {
        return verificacaoService.confirmarEmail(token);
    }

    @PostMapping("/reenviar-verificacao")
    public MensagemResponse reenviarVerificacao(@Valid @RequestBody ReenviarVerificacaoRequest request) {
        return verificacaoService.reenviarVerificacao(request.email());
    }

    @PostMapping("/esqueci-senha")
    public MensagemResponse esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest request) {
        return verificacaoService.esqueciSenha(request.email());
    }

    @PostMapping("/redefinir-senha")
    public AuthResponse redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {
        return verificacaoService.redefinirSenha(request.token(), request.novaSenha());
    }
}
