package br.com.aroeira.fila.estimativa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CalculoEstimativaTest {

    @Test
    void ninguemAFrenteEhAgora() {
        assertThat(CalculoEstimativa.calcular(0, 6, 3)).isEqualTo(Faixa.AGORA);
    }

    @Test
    void dividePelosGuichesEArredondaEmCincoMinutos() {
        // 10 pessoas × 6 min ÷ 3 guichês = 20 min → de 15 (20 × 0,8 = 16, para baixo) a 30 (26, para cima)
        assertThat(CalculoEstimativa.calcular(10, 6, 3)).isEqualTo(new Faixa(15, 30));
    }

    @Test
    void semGuicheAtivoContaComUm() {
        assertThat(CalculoEstimativa.calcular(5, 6, 0)).isEqualTo(CalculoEstimativa.calcular(5, 6, 1));
    }

    @Test
    void faixaNuncaFicaVazia() {
        for (int pessoas = 1; pessoas < 200; pessoas++) {
            Faixa faixa = CalculoEstimativa.calcular(pessoas, 6.5, 3);
            assertThat(faixa.maximo()).isGreaterThan(faixa.minimo());
        }
    }

    @Test
    void recusaDadosInvalidos() {
        assertThatThrownBy(() -> CalculoEstimativa.calcular(-1, 6, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CalculoEstimativa.calcular(1, 0, 3)).isInstanceOf(IllegalArgumentException.class);
    }
}
