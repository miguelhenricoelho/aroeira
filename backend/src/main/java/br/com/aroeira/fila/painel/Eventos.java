package br.com.aroeira.fila.painel;

import br.com.aroeira.fila.senhas.EstadoSenha;
import java.time.Instant;

/** Eventos publicados pelos serviços e enviados em tempo real só depois que a transação confirma. */
public final class Eventos {

    private Eventos() {
    }

    /** A fila de uma unidade mudou: quem acompanha pede de novo a sua posição. */
    public record FilaAlterada(String unidadeSlug, Instant momento) {
    }

    /** Uma senha foi chamada (ou chamada de novo) num guichê: vai para o painel da TV. */
    public record SenhaChamada(String unidadeSlug, String codigo, int guiche, boolean preferencial,
                               int chamada, Instant momento) {
    }

    /** O estado de uma senha mudou: vai para o celular de quem tem o link dela. */
    public record SenhaAlterada(String token, EstadoSenha estado, Integer guiche, Instant momento) {
    }
}
