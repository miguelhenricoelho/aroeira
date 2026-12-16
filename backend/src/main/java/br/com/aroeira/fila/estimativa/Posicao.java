package br.com.aroeira.fila.estimativa;

/** Quantas pessoas estão à frente e a faixa de espera. Pode subir: prioridades legais passam à frente. */
public record Posicao(int pessoasAFrente, Faixa estimativa) {

    public static final Posicao NENHUMA = new Posicao(0, Faixa.AGORA);
}
