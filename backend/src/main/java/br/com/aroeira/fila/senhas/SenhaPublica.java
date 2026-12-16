package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.estimativa.Faixa;
import java.time.Instant;
import java.util.List;

/** O que o papel, o totem e a página de acompanhamento mostram. Sem nenhum dado pessoal. */
public record SenhaPublica(
        String codigo,
        String codigoCurto,
        String token,
        String unidade,
        String estado,
        String nivel,
        boolean preferencial,
        int pessoasAFrente,
        Faixa estimativa,
        Integer guiche,
        int chamadas,
        List<String> servicos,
        Instant emitidaEm) {
}
