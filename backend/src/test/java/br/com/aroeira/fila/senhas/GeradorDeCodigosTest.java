package br.com.aroeira.fila.senhas;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GeradorDeCodigosTest {

    private final GeradorDeCodigos gerador = new GeradorDeCodigos(new SecureRandom());

    @Test
    void tokenTem128BitsEmBase64ParaUrl() {
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 2000; i++) {
            String token = gerador.token();
            assertThat(token).hasSize(22).matches("[A-Za-z0-9_-]+");
            tokens.add(token);
        }
        assertThat(tokens).hasSize(2000);
    }

    @Test
    void codigoCurtoUsaSoCaracteresQueNaoSeConfundem() {
        for (int i = 0; i < 2000; i++) {
            String codigo = gerador.codigoCurto();
            assertThat(codigo).hasSize(4).doesNotContainAnyWhitespaces();
            assertThat(GeradorDeCodigos.codigoCurtoValido(codigo)).isTrue();
            assertThat(codigo).doesNotContain("0", "O", "1", "I", "5", "S", "8", "B");
        }
    }

    @Test
    void normalizaOQueAPessoaDigitou() {
        assertThat(GeradorDeCodigos.normalizarCodigoCurto(" k7-mp ")).isEqualTo("K7MP");
        assertThat(GeradorDeCodigos.normalizarCodigoCurto(null)).isEmpty();
    }

    @Test
    void codigoDaSenhaTemTresDigitos() {
        assertThat(GeradorDeCodigos.codigoDaSenha("N", 7)).isEqualTo("N007");
        assertThat(GeradorDeCodigos.codigoDaSenha("P", 123)).isEqualTo("P123");
    }
}
