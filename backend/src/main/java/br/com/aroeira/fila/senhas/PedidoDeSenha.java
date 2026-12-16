package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.filas.Nivel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** O que o totem envia: o nível (nunca o motivo da prioridade) e os exames marcados. */
public record PedidoDeSenha(
        @NotNull(message = "escolha o tipo de atendimento") Nivel nivel,
        @NotEmpty(message = "marque pelo menos um exame")
        @Size(max = 4, message = "marque no máximo 4 exames")
        List<@NotBlank String> servicos) {
}
