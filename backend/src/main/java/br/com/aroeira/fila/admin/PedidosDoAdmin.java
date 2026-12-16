package br.com.aroeira.fila.admin;

import br.com.aroeira.fila.auth.Papel;
import br.com.aroeira.fila.filas.ModoPrioridade;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corpos aceitos pelo painel administrativo, já com os limites que o banco também confere. */
public final class PedidosDoAdmin {

    private PedidosDoAdmin() {
    }

    public record Regra(@NotNull ModoPrioridade modo,
                        @Min(1) @Max(20) int intercalarACada,
                        @Min(0) @Max(50) int limiteFilaPreferencial,
                        @Min(1) @Max(120) int minutosPadraoAtendimento) {
    }

    public record NovoGuiche(@Min(1) @Max(99) int numero, boolean preferencial) {
    }

    public record AlteracaoDeGuiche(boolean ativo, boolean preferencial) {
    }

    public record NovoUsuario(@NotBlank @Size(max = 80) String nome,
                              @NotBlank @Email @Size(max = 160) String email,
                              @NotBlank @Size(min = 10, max = 200, message = "use pelo menos 10 caracteres") String senha,
                              @NotNull Papel papel) {
    }

    public record AlteracaoDeUsuario(@NotNull Papel papel, boolean ativo) {
    }

    public record SenhaDaArea(@NotBlank @Size(min = 8, max = 200, message = "use pelo menos 8 caracteres") String senha) {
    }
}
