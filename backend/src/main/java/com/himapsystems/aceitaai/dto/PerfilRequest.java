package com.himapsystems.aceitaai.dto;

import com.himapsystems.aceitaai.util.MensagemWhatsapp;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** CPF/CNPJ e e-mail nao entram aqui: o documento faz parte do comprovante e o e-mail e o login. */
public record PerfilRequest(
        @NotBlank @Size(max = 120) String nomeDono,
        @NotBlank @Size(max = 120) String nomeNegocio,
        @NotBlank @Size(max = 30) String whatsapp,
        @Size(max = 9) String cep,
        @Size(max = 150) String logradouro,
        @Size(max = 20) String numero,
        @Size(max = 80) String complemento,
        @Size(max = 80) String bairro,
        @Size(max = 80) String cidade,
        @Size(max = 2) String estado,
        @Size(max = MensagemWhatsapp.TAMANHO_MAXIMO) String mensagemWhatsapp
) {}
