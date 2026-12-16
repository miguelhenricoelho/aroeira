package br.com.aroeira.fila.relatorios;

import java.time.LocalDate;
import java.util.List;

/** Números de um período. Tempos em minutos, com uma casa decimal. */
public record Relatorio(
        LocalDate de,
        LocalDate ate,
        long emitidas,
        long finalizadas,
        long ausentes,
        long canceladas,
        double esperaMediaMinutos,
        double atendimentoMedioMinutos,
        List<PorHora> porHora,
        List<PorNivel> porNivel,
        List<PorDia> porDia) {

    public record PorHora(int hora, long emitidas) {
    }

    public record PorNivel(String nivel, long emitidas, double esperaMediaMinutos) {
    }

    public record PorDia(LocalDate dia, long emitidas, double esperaMediaMinutos) {
    }
}
