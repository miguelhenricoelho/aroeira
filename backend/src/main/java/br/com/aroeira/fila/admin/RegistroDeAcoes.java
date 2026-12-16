package br.com.aroeira.fila.admin;

import java.time.Clock;
import java.time.Instant;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Guarda quem mudou o quê no painel administrativo. Nunca registra senhas nem dados de pacientes. */
@Component
public class RegistroDeAcoes {

    private static final int TAMANHO_MAXIMO = 400;

    private final JdbcClient jdbc;
    private final Clock relogio;

    public RegistroDeAcoes(DataSource dataSource, Clock relogio) {
        this.jdbc = JdbcClient.create(dataSource);
        this.relogio = relogio;
    }

    public void registrar(Long usuarioId, String acao, String detalhe) {
        String texto = detalhe.length() > TAMANHO_MAXIMO ? detalhe.substring(0, TAMANHO_MAXIMO) : detalhe;
        jdbc.sql("insert into log_admin (usuario_id, acao, detalhe, criado_em) values (:usuario, :acao, :detalhe, :em)")
                .param("usuario", usuarioId)
                .param("acao", acao)
                .param("detalhe", texto)
                .param("em", java.sql.Timestamp.from(Instant.now(relogio)))
                .update();
    }
}
