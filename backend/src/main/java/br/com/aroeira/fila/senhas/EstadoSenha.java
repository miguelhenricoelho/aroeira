package br.com.aroeira.fila.senhas;

import java.util.Set;

/** emitida → chamada → em atendimento → finalizada; da chamada pode virar ausente; da emitida, cancelada. */
public enum EstadoSenha {
    EMITIDA,
    CHAMADA,
    EM_ATENDIMENTO,
    FINALIZADA,
    AUSENTE,
    CANCELADA;

    public static final Set<EstadoSenha> NO_GUICHE = Set.of(CHAMADA, EM_ATENDIMENTO);

    public boolean encerrada() {
        return this == FINALIZADA || this == AUSENTE || this == CANCELADA;
    }
}
