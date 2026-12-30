package com.himapsystems.aceitaai.controller;

import com.himapsystems.aceitaai.dto.AuthResponse;
import com.himapsystems.aceitaai.dto.CadastroRequest;
import com.himapsystems.aceitaai.dto.LoginRequest;
import com.himapsystems.aceitaai.service.AuthService;
import com.himapsystems.aceitaai.service.DemoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final DemoService demoService;

    public AuthController(AuthService authService, DemoService demoService) {
        this.authService = authService;
        this.demoService = demoService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<AuthResponse> cadastrar(@Valid @RequestBody CadastroRequest request) {
        return ResponseEntity.ok(authService.cadastrar(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/demo")
    public ResponseEntity<AuthResponse> demo() {
        return ResponseEntity.ok(demoService.entrar());
    }
}
