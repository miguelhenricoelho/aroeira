package br.com.aroeira.fila.filas;

import br.com.aroeira.fila.global.FusoHorario;
import br.com.aroeira.fila.senhas.EstadoSenha;
import br.com.aroeira.fila.senhas.Senha;
import br.com.aroeira.fila.senhas.SenhaEvento;
import br.com.aroeira.fila.senhas.SenhaEventoRepositorio;
import br.com.aroeira.fila.senhas.SenhaRepositorio;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * A numeração recomeça sozinha a cada dia (o contador é por data). Aqui só encerramos o que ficou
 * aberto de dias anteriores, para nenhum guichê amanhecer ocupado. Roda depois da meia-noite e
 * também ao iniciar, caso o servidor estivesse desligado nesse horário.
 */
@Component
public class EncerramentoDoDia {

    private static final Logger log = LoggerFactory.getLogger(EncerramentoDoDia.class);
    private static final Set<EstadoSenha> ABERTAS = Set.of(EstadoSenha.EMITIDA, EstadoSenha.CHAMADA,
            EstadoSenha.EM_ATENDIMENTO);

    private final SenhaRepositorio senhas;
    private final SenhaEventoRepositorio eventos;
    private final Clock relogio;

    public EncerramentoDoDia(SenhaRepositorio senhas, SenhaEventoRepositorio eventos, Clock relogio) {
        this.senhas = senhas;
        this.eventos = eventos;
        this.relogio = relogio;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 5 0 * * *", zone = FusoHorario.NOME)
    @Transactional
    public void encerrarDiasAnteriores() {
        Instant agora = relogio.instant();
        List<Senha> abertas = senhas.findByDataRefBeforeAndEstadoIn(LocalDate.now(relogio), ABERTAS);
        for (Senha senha : abertas) {
            senha.encerrarNoFimDoDia(agora);
            eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.ENCERRADA_NO_FIM_DO_DIA, null, null, agora));
        }
        if (!abertas.isEmpty()) {
            log.info("Senhas de dias anteriores encerradas: {}", abertas.size());
        }
    }
}
