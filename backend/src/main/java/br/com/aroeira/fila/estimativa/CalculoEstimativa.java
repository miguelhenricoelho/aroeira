package br.com.aroeira.fila.estimativa;

/**
 * Converte "pessoas à frente" em uma faixa de minutos.
 * A conta é: pessoas à frente × minutos por atendimento ÷ guichês ativos,
 * com folga de 20% para menos e 30% para mais, arredondada em múltiplos de 5.
 */
public final class CalculoEstimativa {

    private static final double FOLGA_PARA_MENOS = 0.8;
    private static final double FOLGA_PARA_MAIS = 1.3;
    private static final int PASSO_EM_MINUTOS = 5;

    private CalculoEstimativa() {
    }

    public static Faixa calcular(int pessoasAFrente, double minutosPorAtendimento, int guichesAtivos) {
        if (pessoasAFrente < 0 || minutosPorAtendimento <= 0) {
            throw new IllegalArgumentException("Dados inválidos para a estimativa");
        }
        if (pessoasAFrente == 0) {
            return Faixa.AGORA;
        }
        int guiches = Math.max(1, guichesAtivos);
        double minutos = pessoasAFrente * minutosPorAtendimento / guiches;
        int minimo = arredondarParaBaixo(minutos * FOLGA_PARA_MENOS);
        int maximo = arredondarParaCima(minutos * FOLGA_PARA_MAIS);
        if (maximo <= minimo) {
            maximo = minimo + PASSO_EM_MINUTOS;
        }
        return new Faixa(minimo, maximo);
    }

    private static int arredondarParaBaixo(double minutos) {
        return (int) Math.floor(minutos / PASSO_EM_MINUTOS) * PASSO_EM_MINUTOS;
    }

    private static int arredondarParaCima(double minutos) {
        return (int) Math.ceil(minutos / PASSO_EM_MINUTOS) * PASSO_EM_MINUTOS;
    }
}
