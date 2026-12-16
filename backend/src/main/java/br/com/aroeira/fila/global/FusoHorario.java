package br.com.aroeira.fila.global;

import java.time.ZoneId;

/** A clínica fica em Fortaleza: o dia da senha (e o reinício da numeração) segue este fuso. */
public final class FusoHorario {

    public static final String NOME = "America/Fortaleza";
    public static final ZoneId ZONA = ZoneId.of(NOME);

    private FusoHorario() {
    }
}
