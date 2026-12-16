package br.com.aroeira.fila.guiches;

import java.time.Instant;
import java.util.List;

/** O que a tela do guichê recebe. Nenhum campo identifica a pessoa: só código, nível e exames. */
public final class VisoesDoGuiche {

    private VisoesDoGuiche() {
    }

    public record SenhaNoGuiche(Long id, String codigo, String nivel, boolean preferencial, String estado,
                                int chamadas, int maximoDeChamadas, List<String> servicos, Instant emitidaEm,
                                Instant chamadaEm) {
    }

    public record GuicheComSenha(Long id, int numero, boolean preferencial, boolean ativo, SenhaNoGuiche senha) {
    }

    public record SenhaNaFila(String codigo, String nivel, boolean preferencial, List<String> servicos,
                              Instant emitidaEm) {
    }

    public record PainelDaEquipe(String modo, long aguardandoNormal, long aguardandoPreferencial,
                                 List<GuicheComSenha> guiches, List<SenhaNaFila> proximas) {
    }
}
