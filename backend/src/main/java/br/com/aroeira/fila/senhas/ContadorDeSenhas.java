package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.filas.Serie;
import java.time.LocalDate;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Numeração diária por série (N001, P001…). Um único comando no banco incrementa e devolve o número,
 * então duas emissões ao mesmo tempo nunca recebem o mesmo número. Cada dia começa uma linha nova.
 */
@Component
public class ContadorDeSenhas {

    private final JdbcClient jdbc;

    public ContadorDeSenhas(DataSource dataSource) {
        this.jdbc = JdbcClient.create(dataSource);
    }

    public int proximo(Long unidadeId, LocalDate dataRef, Serie serie) {
        return jdbc.sql("""
                        insert into contador_senha (unidade_id, data_ref, serie, ultimo)
                        values (:unidadeId, :dataRef, :serie, 1)
                        on conflict (unidade_id, data_ref, serie)
                        do update set ultimo = contador_senha.ultimo + 1
                        returning ultimo
                        """)
                .param("unidadeId", unidadeId)
                .param("dataRef", dataRef)
                .param("serie", serie.name())
                .query(Integer.class)
                .single();
    }

    public void zerar(Long unidadeId, LocalDate dataRef) {
        jdbc.sql("delete from contador_senha where unidade_id = :unidadeId and data_ref = :dataRef")
                .param("unidadeId", unidadeId)
                .param("dataRef", dataRef)
                .update();
    }
}
