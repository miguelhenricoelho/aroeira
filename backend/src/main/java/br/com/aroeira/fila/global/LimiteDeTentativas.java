package br.com.aroeira.fila.global;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Limite simples por chave (por exemplo, "login:IP"), em memória.
 * Basta para uma instância só; com várias instâncias, trocar por um armazenamento compartilhado.
 */
@Component
public class LimiteDeTentativas {

    private static final Duration JANELA_MAXIMA = Duration.ofMinutes(15);

    private final Clock relogio;
    private final Map<String, Deque<Instant>> tentativas = new ConcurrentHashMap<>();

    public LimiteDeTentativas(Clock relogio) {
        this.relogio = relogio;
    }

    public void registrar(String chave, int maximo, Duration janela) {
        Instant agora = relogio.instant();
        Instant inicio = agora.minus(janela);
        Deque<Instant> fila = tentativas.computeIfAbsent(chave, k -> new ArrayDeque<>());
        synchronized (fila) {
            while (!fila.isEmpty() && fila.peekFirst().isBefore(inicio)) {
                fila.pollFirst();
            }
            if (fila.size() >= maximo) {
                throw new MuitasTentativasException();
            }
            fila.addLast(agora);
        }
    }

    @Scheduled(fixedDelay = 300_000)
    public void limparAntigas() {
        Instant limite = relogio.instant().minus(JANELA_MAXIMA);
        tentativas.entrySet().removeIf(entrada -> {
            Deque<Instant> fila = entrada.getValue();
            synchronized (fila) {
                return fila.isEmpty() || fila.peekLast().isBefore(limite);
            }
        });
    }
}
