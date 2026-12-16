package br.com.aroeira.fila.filas;

import java.util.Arrays;

/**
 * Nível de prioridade guardado na senha. É o único dado sobre a pessoa que o sistema guarda (LGPD).
 * Dentro da fila P, o número menor é chamado antes:
 * 80 anos ou mais (Estatuto da Pessoa Idosa, art. 3º, §2º), depois os demais grupos da Lei 10.048/2000
 * e, por último, os doadores de sangue, que a lei coloca depois de todos os outros prioritários.
 */
public enum Nivel {
    NORMAL(0, Serie.N, "Normal"),
    ESPECIAL(1, Serie.P, "Prioridade especial (80 anos ou mais)"),
    PREFERENCIAL(2, Serie.P, "Preferencial"),
    DOADOR(3, Serie.P, "Doador de sangue");

    private final int codigo;
    private final Serie serie;
    private final String rotulo;

    Nivel(int codigo, Serie serie, String rotulo) {
        this.codigo = codigo;
        this.serie = serie;
        this.rotulo = rotulo;
    }

    public int codigo() {
        return codigo;
    }

    public Serie serie() {
        return serie;
    }

    public String rotulo() {
        return rotulo;
    }

    public boolean preferencial() {
        return serie == Serie.P;
    }

    public static Nivel doCodigo(int codigo) {
        return Arrays.stream(values())
                .filter(nivel -> nivel.codigo == codigo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nível de prioridade desconhecido: " + codigo));
    }
}
