package br.com.aroeira.fila.horario;

import br.com.aroeira.fila.filas.Unidade;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
public class HorarioServico {

    private static final int DIAS_PROCURANDO_ABERTURA = 14;

    private final JdbcClient jdbc;
    private final boolean sempreAberto;

    public HorarioServico(DataSource dataSource, @Value("${aroeira.horario.sempre-aberto:false}") boolean sempreAberto) {
        this.jdbc = JdbcClient.create(dataSource);
        this.sempreAberto = sempreAberto;
    }

    public SituacaoDoHorario situacao(Unidade unidade, LocalDateTime agora) {
        if (sempreAberto || unidade.isDemonstracao()) {
            return new SituacaoDoHorario(EstadoDoHorario.ABERTO, null, null);
        }
        Optional<Expediente> hoje = expediente(unidade.getId(), agora.toLocalDate());
        if (hoje.isPresent()) {
            Expediente expediente = hoje.get();
            LocalTime hora = agora.toLocalTime();
            if (!hora.isBefore(expediente.abre()) && hora.isBefore(expediente.fecha())) {
                boolean pico = expediente.picoAte() != null && hora.isBefore(expediente.picoAte());
                return new SituacaoDoHorario(pico ? EstadoDoHorario.PICO : EstadoDoHorario.ABERTO,
                        agora.toLocalDate().atTime(expediente.fecha()), null);
            }
        }
        return new SituacaoDoHorario(EstadoDoHorario.FECHADO, null, proximaAbertura(unidade.getId(), agora));
    }

    public void exigirAberto(Unidade unidade, LocalDateTime agora) {
        if (!situacao(unidade, agora).aberto()) {
            throw new ForaDoHorarioException();
        }
    }

    private LocalDateTime proximaAbertura(Long unidadeId, LocalDateTime agora) {
        for (int dias = 0; dias <= DIAS_PROCURANDO_ABERTURA; dias++) {
            LocalDate data = agora.toLocalDate().plusDays(dias);
            Optional<Expediente> expediente = expediente(unidadeId, data);
            if (expediente.isPresent()) {
                LocalDateTime abertura = data.atTime(expediente.get().abre());
                if (abertura.isAfter(agora)) {
                    return abertura;
                }
            }
        }
        return null;
    }

    private Optional<Expediente> expediente(Long unidadeId, LocalDate data) {
        boolean feriado = jdbc.sql("select count(*) from feriado where unidade_id = :unidadeId and data = :data")
                .param("unidadeId", unidadeId)
                .param("data", data)
                .query(Long.class)
                .single() > 0;
        if (feriado) {
            return Optional.empty();
        }
        return jdbc.sql("""
                        select abre, fecha, pico_ate
                        from horario_funcionamento
                        where unidade_id = :unidadeId and dia_semana = :diaSemana
                        """)
                .param("unidadeId", unidadeId)
                .param("diaSemana", data.getDayOfWeek().getValue())
                .query((linha, numero) -> new Expediente(
                        linha.getObject("abre", LocalTime.class),
                        linha.getObject("fecha", LocalTime.class),
                        linha.getObject("pico_ate", LocalTime.class)))
                .optional();
    }

    private record Expediente(LocalTime abre, LocalTime fecha, LocalTime picoAte) {
    }
}
