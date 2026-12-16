package br.com.aroeira.fila.senhas;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SenhaEventoRepositorio extends JpaRepository<SenhaEvento, Long> {

    /** Quantas senhas N o guichê chamou hoje desde a última senha P que ele chamou. */
    @Query(value = """
            select count(*)
            from senha_evento e
            join senha s on s.id = e.senha_id
            where e.guiche_id = :guicheId
              and e.tipo = 'CHAMADA'
              and s.data_ref = :dataRef
              and s.serie = 'N'
              and e.criado_em > coalesce((
                  select max(e2.criado_em)
                  from senha_evento e2
                  join senha s2 on s2.id = e2.senha_id
                  where e2.guiche_id = :guicheId
                    and e2.tipo = 'CHAMADA'
                    and s2.data_ref = :dataRef
                    and s2.serie = 'P'), cast('-infinity' as timestamptz))
            """, nativeQuery = true)
    long contarNormaisDesdeUltimaPreferencial(@Param("guicheId") Long guicheId, @Param("dataRef") LocalDate dataRef);
}
