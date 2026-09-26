package com.himapsystems.aceitaai.config;

import com.himapsystems.aceitaai.domain.Autonomo;
import com.himapsystems.aceitaai.repository.AutonomoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contas criadas antes da verificacao de e-mail existir nunca clicaram em link nenhum; sem isto, o proximo
 * login delas seria bloqueado do nada. Marca como verificadas so as contas de ANTES do corte abaixo. A data
 * fica fixa (nao e "agora"): assim, depois do primeiro deploy, contas novas legitimamente nao verificadas
 * continuam bloqueadas em todo restart seguinte, em vez de serem perdoadas de novo a cada subida do servidor.
 */
@Component
public class VerificacaoDeEmailGrandfather implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(VerificacaoDeEmailGrandfather.class);
    private static final LocalDateTime CORTE = LocalDateTime.of(2026, 9, 26, 0, 0);

    private final AutonomoRepository autonomoRepository;

    public VerificacaoDeEmailGrandfather(AutonomoRepository autonomoRepository) {
        this.autonomoRepository = autonomoRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Autonomo> antigas = autonomoRepository.findByEmailVerificadoFalseAndCriadoEmBefore(CORTE);
        if (antigas.isEmpty()) {
            return;
        }
        antigas.forEach(autonomo -> autonomo.setEmailVerificado(true));
        autonomoRepository.saveAll(antigas);
        log.info("{} conta(s) de antes da verificacao de e-mail foram marcadas como verificadas", antigas.size());
    }
}
