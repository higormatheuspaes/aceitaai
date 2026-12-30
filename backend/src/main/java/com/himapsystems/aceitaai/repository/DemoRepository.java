package com.himapsystems.aceitaai.repository;

import com.himapsystems.aceitaai.domain.Autonomo;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/** Limpeza das contas da demonstracao. Os ids devem vir sempre de buscarVencidas. */
public interface DemoRepository extends Repository<Autonomo, Long> {

    @Query("select count(a) from Autonomo a where a.email like :dominio")
    long contarContas(@Param("dominio") String dominio);

    @Query("select a.id from Autonomo a where a.email like :dominio and a.criadoEm < :limite")
    List<Long> buscarVencidas(@Param("dominio") String dominio, @Param("limite") LocalDateTime limite);

    @Modifying
    @Query("delete from Aceite x where x.orcamento.id in "
            + "(select o.id from Orcamento o where o.autonomo.id in :contas)")
    void apagarAceites(@Param("contas") List<Long> contas);

    @Modifying
    @Query("delete from ItemOrcamento x where x.orcamento.id in "
            + "(select o.id from Orcamento o where o.autonomo.id in :contas)")
    void apagarItens(@Param("contas") List<Long> contas);

    @Modifying
    @Query("delete from Orcamento o where o.autonomo.id in :contas")
    void apagarOrcamentos(@Param("contas") List<Long> contas);

    @Modifying
    @Query("delete from Cliente c where c.autonomo.id in :contas")
    void apagarClientes(@Param("contas") List<Long> contas);

    @Modifying
    @Query("delete from Autonomo a where a.id in :contas")
    void apagarContas(@Param("contas") List<Long> contas);
}
