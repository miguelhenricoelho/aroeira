package br.com.aroeira.fila.demo;

import br.com.aroeira.fila.global.NaoEncontradoException;
import java.util.Arrays;

/** As ações do guichê como aparecem no caminho da URL. */
public enum AcaoDoGuiche {
    CHAMAR("chamar"),
    CHAMAR_DE_NOVO("chamar-de-novo"),
    INICIAR("iniciar"),
    FINALIZAR("finalizar"),
    AUSENTE("ausente");

    private final String caminho;

    AcaoDoGuiche(String caminho) {
        this.caminho = caminho;
    }

    public static AcaoDoGuiche doCaminho(String caminho) {
        return Arrays.stream(values())
                .filter(acao -> acao.caminho.equals(caminho))
                .findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Ação de guichê desconhecida."));
    }
}
