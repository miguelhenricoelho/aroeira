package br.com.aroeira.fila.filas;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class RegraPrioridadeTest {

    private static final List<Serie> PREFERENCIAL_PRIMEIRO = List.of(Serie.P, Serie.N);
    private static final List<Serie> NORMAL_PRIMEIRO = List.of(Serie.N, Serie.P);

    @Test
    void modoImediatoChamaPreferencialPrimeiroEmQualquerGuiche() {
        assertThat(RegraPrioridade.ordemDeChamada(ModoPrioridade.IMEDIATA, false, 0, 0, 3, 3))
                .isEqualTo(PREFERENCIAL_PRIMEIRO);
        assertThat(RegraPrioridade.ordemDeChamada(ModoPrioridade.IMEDIATA, true, 0, 0, 3, 3))
                .isEqualTo(PREFERENCIAL_PRIMEIRO);
    }

    @Test
    void guichePreferencialSempreChamaPreferencialPrimeiro() {
        assertThat(RegraPrioridade.ordemDeChamada(ModoPrioridade.GUICHE_PREFERENCIAL, true, 0, 0, 3, 3))
                .isEqualTo(PREFERENCIAL_PRIMEIRO);
    }

    @Test
    void guicheComumSoIntercalaQuandoAFilaPreferencialPassaDoLimite() {
        assertThat(RegraPrioridade.ordemDeChamada(ModoPrioridade.GUICHE_PREFERENCIAL, false, 3, 10, 3, 3))
                .isEqualTo(NORMAL_PRIMEIRO);
        assertThat(RegraPrioridade.ordemDeChamada(ModoPrioridade.GUICHE_PREFERENCIAL, false, 4, 3, 3, 3))
                .isEqualTo(PREFERENCIAL_PRIMEIRO);
    }

    @Test
    void guicheComumEsperaXNormaisAntesDeChamarUmaPreferencial() {
        assertThat(RegraPrioridade.ordemDeChamada(ModoPrioridade.GUICHE_PREFERENCIAL, false, 10, 2, 3, 3))
                .isEqualTo(NORMAL_PRIMEIRO);
        assertThat(RegraPrioridade.ordemDeChamada(ModoPrioridade.GUICHE_PREFERENCIAL, false, 10, 3, 3, 3))
                .isEqualTo(PREFERENCIAL_PRIMEIRO);
    }

    @Test
    void doadorFicaDepoisDosOutrosPrioritariosNaFilaP() {
        assertThat(Nivel.ESPECIAL.codigo()).isLessThan(Nivel.PREFERENCIAL.codigo());
        assertThat(Nivel.PREFERENCIAL.codigo()).isLessThan(Nivel.DOADOR.codigo());
        assertThat(Nivel.DOADOR.serie()).isEqualTo(Serie.P);
        assertThat(Nivel.NORMAL.serie()).isEqualTo(Serie.N);
    }
}
