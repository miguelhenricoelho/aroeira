package br.com.aroeira.fila.filas;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.aroeira.fila.TesteDeIntegracao;
import br.com.aroeira.fila.global.FusoHorario;
import br.com.aroeira.fila.guiches.GuicheServico;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EncerramentoDoDiaTest extends TesteDeIntegracao {

    @Autowired
    private EncerramentoDoDia encerramento;

    @Autowired
    private GuicheServico guiches;

    @Test
    void senhaEsquecidaOntemNaoDeixaOGuicheOcupadoHoje() {
        Long unidadeId = unidade("aroeira");
        Long guicheId = guiche("aroeira", 2);
        LocalDate ontem = LocalDate.now(FusoHorario.ZONA).minusDays(1);
        jdbc.sql("""
                        insert into senha (unidade_id, data_ref, serie, numero, codigo, nivel, token, codigo_curto,
                                           estado, emitida_em, chamada_em, chamadas, guiche_id)
                        values (:unidade, :ontem, 'N', 40, 'N040', 0, 'token-de-ontem-000000', 'KKKK',
                                'CHAMADA', now() - interval '1 day', now() - interval '1 day', 1, :guiche)
                        """)
                .param("unidade", unidadeId).param("ontem", ontem).param("guiche", guicheId).update();

        encerramento.encerrarDiasAnteriores();

        String estado = jdbc.sql("select estado from senha where codigo = 'N040'").query(String.class).single();
        assertThat(estado).isEqualTo("CANCELADA");
        emitir("aroeira", Nivel.NORMAL);
        assertThat(guiches.chamarProxima(unidadeId, guicheId, null).codigo()).isEqualTo("N001");
    }
}
