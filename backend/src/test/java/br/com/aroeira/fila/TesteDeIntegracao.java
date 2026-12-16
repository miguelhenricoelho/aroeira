package br.com.aroeira.fila;

import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.senhas.PedidoDeSenha;
import br.com.aroeira.fila.senhas.SenhaPublica;
import br.com.aroeira.fila.senhas.SenhaServico;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base dos testes de integração: PostgreSQL de verdade num contêiner, iniciado uma vez para todas as
 * classes, e as migrations do Flyway aplicadas nele. Cada teste começa com as filas vazias.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("teste")
public abstract class TesteDeIntegracao {

    @ServiceConnection
    static final PostgreSQLContainer BANCO = new PostgreSQLContainer("postgres:16-alpine");

    static {
        BANCO.start();
    }

    private static final AtomicInteger ENDERECOS = new AtomicInteger(1);

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected SenhaServico senhas;

    @Autowired
    private DataSource dataSource;

    protected JdbcClient jdbc;

    @BeforeEach
    void comecarDoZero() {
        jdbc = JdbcClient.create(dataSource);
        jdbc.sql("delete from senha_evento").update();
        jdbc.sql("delete from senha_servico").update();
        jdbc.sql("delete from senha").update();
        jdbc.sql("delete from contador_senha").update();
        jdbc.sql("delete from token_renovacao").update();
        jdbc.sql("delete from log_admin").update();
        jdbc.sql("delete from usuario where email <> 'admin@teste.fake'").update();
        jdbc.sql("update usuario set ativo = true, papel = 'ADMIN'").update();
        jdbc.sql("delete from guiche where numero > 3").update();
        jdbc.sql("update guiche set ativo = true, preferencial = (numero = 1)").update();
        jdbc.sql("""
                update unidade set modo_prioridade = 'IMEDIATA', intercalar_a_cada = 3,
                       limite_fila_preferencial = 3, minutos_padrao_atendimento = 6
                """).update();
    }

    protected Long unidade(String slug) {
        return jdbc.sql("select id from unidade where slug = :slug").param("slug", slug).query(Long.class).single();
    }

    protected Long guiche(String slug, int numero) {
        return jdbc.sql("""
                        select g.id from guiche g join unidade u on u.id = g.unidade_id
                        where u.slug = :slug and g.numero = :numero
                        """)
                .param("slug", slug).param("numero", numero).query(Long.class).single();
    }

    protected SenhaPublica emitir(String slug, Nivel nivel) {
        return senhas.emitir(slug, new PedidoDeSenha(nivel, List.of("coleta")));
    }

    /** Cada pedido sai de um IP diferente, para o limite de tentativas não misturar um teste com outro. */
    protected static RequestPostProcessor ipNovo() {
        int n = ENDERECOS.getAndIncrement();
        String ip = "10.9." + (n / 250) + "." + (n % 250 + 1);
        return requisicao -> {
            requisicao.setRemoteAddr(ip);
            return requisicao;
        };
    }
}
