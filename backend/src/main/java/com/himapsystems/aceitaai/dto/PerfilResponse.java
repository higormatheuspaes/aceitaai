package com.himapsystems.aceitaai.dto;

public record PerfilResponse(
        String nomeDono,
        String nomeNegocio,
        String documento,
        String whatsapp,
        String email,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String estado,
        String logoUrl,
        String mensagemWhatsapp,
        String mensagemPadrao,
        boolean logoDisponivel
) {}
