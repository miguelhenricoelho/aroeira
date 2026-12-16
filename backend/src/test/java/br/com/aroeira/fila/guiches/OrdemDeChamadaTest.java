package br.com.aroeira.fila.guiches;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.aroeira.fila.TesteDeIntegracao;
import br.com.aroeira.fila.filas.Nivel;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class OrdemDeChamadaTest extends TesteDeIntegracao {

    @Autowired
    private GuicheServico guiches;

    @Test
    void modoImediatoRespeitaANumeracaoENiveisDaLei() {
        emitir("aroeira", Nivel.NORMAL);        // N001
        emitir("aroeira", Nivel.DOADOR);        // P001
        emitir("aroeira", Nivel.PREFERENCIAL);  // P002
        emitir("aroeira", Nivel.ESPECIAL);      // P003
        emitir("aroeira", Nivel.NORMAL);        // N002

        assertThat(chamarTodasNoGuiche(2)).containsExactly("P003", "P002", "P001", "N001", "N002");
    }

    @Test
    void guicheComumIntercalaNoModoGuichePreferencial() {
        jdbc.sql("""
                update unidade set modo_prioridade = 'GUICHE_PREFERENCIAL', intercalar_a_cada = 2,
                       limite_fila_preferencial = 1 where slug = 'aroeira'
                """).update();
        for (int i = 0; i < 6; i++) {
            emitir("aroeira", Nivel.NORMAL);
        }
        for (int i = 0; i < 3; i++) {
            emitir("aroeira", Nivel.PREFERENCIAL);
        }

        // Fila P com 3 (> 1): depois de 2 normais, o guichê comum chama 1 preferencial.
        assertThat(chamarNoGuiche(2, 6)).containsExactly("N001", "N002", "P001", "N003", "N004", "P002");
    }

    @Test
    void guichePreferencialChamaAFilaPPrimeiro() {
        jdbc.sql("update unidade set modo_prioridade = 'GUICHE_PREFERENCIAL' where slug = 'aroeira'").update();
        emitir("aroeira", Nivel.NORMAL);
        emitir("aroeira", Nivel.PREFERENCIAL);

        assertThat(chamarNoGuiche(1, 2)).containsExactly("P001", "N001");
    }

    @Test
    void naoChamaAProximaComOGuicheOcupado() {
        emitir("aroeira", Nivel.NORMAL);
        emitir("aroeira", Nivel.NORMAL);
        Long unidadeId = unidade("aroeira");
        Long guicheId = guiche("aroeira", 2);
        guiches.chamarProxima(unidadeId, guicheId, null);

        assertThatThrownBy(() -> guiches.chamarProxima(unidadeId, guicheId, null))
                .isInstanceOf(GuicheOcupadoException.class);
    }

    @Test
    void unidadesNaoSeMisturam() {
        emitir("demo", Nivel.NORMAL);

        assertThatThrownBy(() -> guiches.chamarProxima(unidade("aroeira"), guiche("aroeira", 2), null))
                .isInstanceOf(FilaVaziaException.class);
    }

    private List<String> chamarTodasNoGuiche(int numero) {
        return chamarNoGuiche(numero, Integer.MAX_VALUE);
    }

    private List<String> chamarNoGuiche(int numero, int quantas) {
        Long unidadeId = unidade("aroeira");
        Long guicheId = guiche("aroeira", numero);
        List<String> codigos = new ArrayList<>();
        while (codigos.size() < quantas) {
            try {
                codigos.add(guiches.chamarProxima(unidadeId, guicheId, null).codigo());
                guiches.finalizar(unidadeId, guicheId, null);
            } catch (FilaVaziaException acabou) {
                break;
            }
        }
        return codigos;
    }
}
