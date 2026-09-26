package com.himapsystems.aceitaai.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ReenviarVerificacaoRequest(@NotBlank @Email String email) {}
