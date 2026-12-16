package br.com.aroeira.fila.demo;

import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.painel.Eventos;
import br.com.aroeira.fila.senhas.ContadorDeSenhas;
import java.time.Clock;
import java.time.LocalDate;
import javax.sql.DataSource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Apaga as senhas de hoje da unidade de demonstração. Nunca toca na unidade real. */
@Component
public class LimpezaDaDemonstracao {

    private final UnidadeRepositorio unidades;
    private final ContadorDeSenhas contador;
    private final ApplicationEventPublisher publicador;
    private final JdbcClient jdbc;
    private final Clock relogio;

    public LimpezaDaDemonstracao(UnidadeRepositorio unidades, ContadorDeSenhas contador,
                                 ApplicationEventPublisher publicador, DataSource dataSource, Clock relogio) {
        this.unidades = unidades;
        this.contador = contador;
        this.publicador = publicador;
        this.jdbc = JdbcClient.create(dataSource);
        this.relogio = relogio;
    }

    @Transactional
    public void limpar() {
        Unidade demo = unidades.buscarPorSlug(Simulador.UNIDADE);
        if (!demo.isDemonstracao()) {
            throw new IllegalStateException("A unidade de demonstração precisa estar marcada como demonstração");
        }
        LocalDate hoje = LocalDate.now(relogio);
        jdbc.sql("delete from senha where unidade_id = :unidadeId and data_ref = :hoje")
                .param("unidadeId", demo.getId())
                .param("hoje", hoje)
                .update();
        contador.zerar(demo.getId(), hoje);
        publicador.publishEvent(new Eventos.FilaAlterada(demo.getSlug(), relogio.instant()));
    }
}
