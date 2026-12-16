package br.com.aroeira.fila.filas;

import java.util.List;

/** Decide de qual fila um guichê tenta chamar primeiro. Sem estado e sem dependência de framework. */
public final class RegraPrioridade {

    private static final List<Serie> PREFERENCIAL_PRIMEIRO = List.of(Serie.P, Serie.N);
    private static final List<Serie> NORMAL_PRIMEIRO = List.of(Serie.N, Serie.P);

    private RegraPrioridade() {
    }

    /**
     * @param modo                  modo configurado no painel administrativo
     * @param guichePreferencial    se o guichê que está chamando é o preferencial
     * @param filaPreferencial      quantas senhas P estão aguardando
     * @param normaisSeguidos       quantas senhas N este guichê chamou desde a última P
     * @param intercalarACada       X: no modo guichê preferencial, um comum chama 1 P a cada X normais
     * @param limiteFilaPreferencial Y: a intercalação só começa quando a fila P passa de Y pessoas
     * @return as séries na ordem em que o guichê deve procurar a próxima senha
     */
    public static List<Serie> ordemDeChamada(ModoPrioridade modo,
                                             boolean guichePreferencial,
                                             int filaPreferencial,
                                             int normaisSeguidos,
                                             int intercalarACada,
                                             int limiteFilaPreferencial) {
        if (modo == ModoPrioridade.IMEDIATA || guichePreferencial) {
            return PREFERENCIAL_PRIMEIRO;
        }
        boolean filaPreferencialGrande = filaPreferencial > limiteFilaPreferencial;
        boolean chegouAVez = normaisSeguidos >= intercalarACada;
        return filaPreferencialGrande && chegouAVez ? PREFERENCIAL_PRIMEIRO : NORMAL_PRIMEIRO;
    }
}
