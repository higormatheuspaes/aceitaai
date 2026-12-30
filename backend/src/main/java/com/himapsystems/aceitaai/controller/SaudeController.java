package com.himapsystems.aceitaai.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Diz se o servidor acordou e se o banco responde. Tambem serve para um monitor externo manter os dois ativos. */
@RestController
@RequestMapping("/publico/saude")
public class SaudeController {

    private final JdbcTemplate jdbc;

    public SaudeController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Map<String, String> verificar() {
        jdbc.queryForObject("select 1", Integer.class);
        return Map.of("status", "ok");
    }
}
