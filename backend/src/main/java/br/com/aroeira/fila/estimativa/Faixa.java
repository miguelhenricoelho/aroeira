package br.com.aroeira.fila.estimativa;

/** Estimativa de espera em minutos, sempre mostrada como faixa ("de 10 a 15 min"). */
public record Faixa(int minimo, int maximo) {

    public static final Faixa AGORA = new Faixa(0, 0);

    public Faixa {
        if (minimo < 0 || maximo < minimo) {
            throw new IllegalArgumentException("Faixa inválida: " + minimo + " a " + maximo);
        }
    }
}
