package br.com.aroeira.fila.painel;

import java.time.Instant;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Leva os eventos para o WebSocket (STOMP). Os tópicos só carregam código da senha, guichê e estado:
 * nada que identifique a pessoa.
 */
@Component
public class NotificadorTempoReal {

    private final SimpMessagingTemplate mensagens;

    public NotificadorTempoReal(SimpMessagingTemplate mensagens) {
        this.mensagens = mensagens;
    }

    public static String topicoDaFila(String unidadeSlug) {
        return "/topic/unidades/" + unidadeSlug + "/fila";
    }

    public static String topicoDasChamadas(String unidadeSlug) {
        return "/topic/unidades/" + unidadeSlug + "/chamadas";
    }

    public static String topicoDaSenha(String token) {
        return "/topic/senhas/" + token;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void filaAlterada(Eventos.FilaAlterada evento) {
        mensagens.convertAndSend(topicoDaFila(evento.unidadeSlug()), new AvisoDeFila(evento.momento()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void senhaChamada(Eventos.SenhaChamada evento) {
        mensagens.convertAndSend(topicoDasChamadas(evento.unidadeSlug()), new ChamadaNoPainel(
                evento.codigo(), evento.guiche(), evento.preferencial(), evento.chamada(), evento.momento()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void senhaAlterada(Eventos.SenhaAlterada evento) {
        mensagens.convertAndSend(topicoDaSenha(evento.token()), new AvisoDeSenha(
                evento.estado().name(), evento.guiche(), evento.momento()));
    }

    public record AvisoDeFila(Instant momento) {
    }

    public record ChamadaNoPainel(String codigo, int guiche, boolean preferencial, int chamada, Instant momento) {
    }

    public record AvisoDeSenha(String estado, Integer guiche, Instant momento) {
    }
}
