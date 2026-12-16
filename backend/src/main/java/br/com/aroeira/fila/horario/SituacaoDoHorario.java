package br.com.aroeira.fila.horario;

import java.time.LocalDateTime;

/**
 * @param estado         aberto, pico (6h às 9h) ou fechado
 * @param fechaAs        quando fecha hoje (nulo se fechado)
 * @param proximaAbertura a próxima abertura (nula se aberto)
 */
public record SituacaoDoHorario(EstadoDoHorario estado, LocalDateTime fechaAs, LocalDateTime proximaAbertura) {

    public boolean aberto() {
        return estado != EstadoDoHorario.FECHADO;
    }
}
