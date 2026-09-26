package com.himapsystems.aceitaai.controller;

import com.himapsystems.aceitaai.dto.AuthResponse;
import com.himapsystems.aceitaai.dto.PerfilRequest;
import com.himapsystems.aceitaai.dto.PerfilResponse;
import com.himapsystems.aceitaai.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/perfil")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public PerfilResponse buscar(@AuthenticationPrincipal Long autonomoId) {
        return perfilService.buscar(autonomoId);
    }

    @PutMapping
    public AuthResponse atualizar(
            @AuthenticationPrincipal Long autonomoId,
            @Valid @RequestBody PerfilRequest request
    ) {
        return perfilService.atualizar(autonomoId, request);
    }

    @PutMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PerfilResponse trocarLogo(
            @AuthenticationPrincipal Long autonomoId,
            @RequestParam("arquivo") MultipartFile arquivo
    ) throws IOException {
        return perfilService.trocarLogo(autonomoId, arquivo.getBytes());
    }

    @DeleteMapping("/logo")
    public PerfilResponse removerLogo(@AuthenticationPrincipal Long autonomoId) {
        return perfilService.removerLogo(autonomoId);
    }
}
