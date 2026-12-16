package br.com.aroeira.fila.admin;

import java.time.Instant;

public final class VisoesDoAdmin {

    private VisoesDoAdmin() {
    }

    public record Regra(String modo, int intercalarACada, int limiteFilaPreferencial, int minutosPadraoAtendimento) {
    }

    public record GuicheDoAdmin(Long id, int numero, boolean preferencial, boolean ativo) {
    }

    public record UsuarioDoAdmin(Long id, String nome, String email, String papel, boolean ativo, Instant criadoEm) {
    }
}
