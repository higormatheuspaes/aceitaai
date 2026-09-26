package com.himapsystems.aceitaai.repository;

import com.himapsystems.aceitaai.domain.TipoToken;
import com.himapsystems.aceitaai.domain.TokenAutonomo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenAutonomoRepository extends JpaRepository<TokenAutonomo, Long> {

    Optional<TokenAutonomo> findByTokenHashAndTipo(String tokenHash, TipoToken tipo);

    Optional<TokenAutonomo> findFirstByAutonomoIdAndTipoOrderByCriadoEmDesc(Long autonomoId, TipoToken tipo);

    /** Invalida os links anteriores ao emitir um novo, para que so o ultimo e-mail enviado funcione. */
    void deleteByAutonomoIdAndTipoAndUsadoEmIsNull(Long autonomoId, TipoToken tipo);
}
