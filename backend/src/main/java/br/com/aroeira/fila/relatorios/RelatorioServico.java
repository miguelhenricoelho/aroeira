package br.com.aroeira.fila.relatorios;

import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.global.FusoHorario;
import br.com.aroeira.fila.global.RequisicaoInvalidaException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Relatórios do painel administrativo e exportação em CSV. Nada aqui identifica pacientes. */
@Service
@Transactional(readOnly = true)
public class RelatorioServico {

    static final int DIAS_NO_MAXIMO = 92;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JdbcClient jdbc;

    public RelatorioServico(DataSource dataSource) {
        this.jdbc = JdbcClient.create(dataSource);
    }

    public Relatorio gerar(Long unidadeId, LocalDate de, LocalDate ate) {
        validarPeriodo(de, ate);
        Totais totais = jdbc.sql("""
                        select count(*) as emitidas,
                               count(*) filter (where estado = 'FINALIZADA') as finalizadas,
                               count(*) filter (where estado = 'AUSENTE') as ausentes,
                               count(*) filter (where estado = 'CANCELADA') as canceladas,
                               coalesce(avg(extract(epoch from (chamada_em - emitida_em)))
                                        filter (where chamada_em is not null), 0) / 60 as espera,
                               coalesce(avg(extract(epoch from (finalizada_em - atendimento_em)))
                                        filter (where estado = 'FINALIZADA' and atendimento_em is not null), 0) / 60
                                   as atendimento
                        from senha
                        where unidade_id = :unidadeId and data_ref between :de and :ate
                        """)
                .param("unidadeId", unidadeId).param("de", de).param("ate", ate)
                .query((linha, n) -> new Totais(linha.getLong("emitidas"), linha.getLong("finalizadas"),
                        linha.getLong("ausentes"), linha.getLong("canceladas"),
                        linha.getDouble("espera"), linha.getDouble("atendimento")))
                .single();

        List<Relatorio.PorHora> porHora = jdbc.sql("""
                        select cast(extract(hour from (emitida_em at time zone :fuso)) as integer) as hora,
                               count(*) as emitidas
                        from senha
                        where unidade_id = :unidadeId and data_ref between :de and :ate
                        group by 1
                        order by 1
                        """)
                .param("fuso", FusoHorario.NOME).param("unidadeId", unidadeId).param("de", de).param("ate", ate)
                .query((linha, n) -> new Relatorio.PorHora(linha.getInt("hora"), linha.getLong("emitidas")))
                .list();

        List<Relatorio.PorNivel> porNivel = jdbc.sql("""
                        select nivel,
                               count(*) as emitidas,
                               coalesce(avg(extract(epoch from (chamada_em - emitida_em)))
                                        filter (where chamada_em is not null), 0) / 60 as espera
                        from senha
                        where unidade_id = :unidadeId and data_ref between :de and :ate
                        group by nivel
                        order by nivel
                        """)
                .param("unidadeId", unidadeId).param("de", de).param("ate", ate)
                .query((linha, n) -> new Relatorio.PorNivel(Nivel.doCodigo(linha.getInt("nivel")).rotulo(),
                        linha.getLong("emitidas"), umaCasa(linha.getDouble("espera"))))
                .list();

        List<Relatorio.PorDia> porDia = jdbc.sql("""
                        select data_ref,
                               count(*) as emitidas,
                               coalesce(avg(extract(epoch from (chamada_em - emitida_em)))
                                        filter (where chamada_em is not null), 0) / 60 as espera
                        from senha
                        where unidade_id = :unidadeId and data_ref between :de and :ate
                        group by data_ref
                        order by data_ref
                        """)
                .param("unidadeId", unidadeId).param("de", de).param("ate", ate)
                .query((linha, n) -> new Relatorio.PorDia(linha.getObject("data_ref", LocalDate.class),
                        linha.getLong("emitidas"), umaCasa(linha.getDouble("espera"))))
                .list();

        return new Relatorio(de, ate, totais.emitidas(), totais.finalizadas(), totais.ausentes(), totais.canceladas(),
                umaCasa(totais.espera()), umaCasa(totais.atendimento()), porHora, porNivel, porDia);
    }

    /** Uma linha por senha, separada por ponto e vírgula, que abre direto no Excel em português. */
    public String csv(Long unidadeId, LocalDate de, LocalDate ate) {
        validarPeriodo(de, ate);
        StringBuilder csv = new StringBuilder("﻿");
        csv.append("data;senha;tipo;exames;estado;guiche;emitida;chamada;finalizada;espera_min\n");
        jdbc.sql("""
                        select s.data_ref, s.codigo, s.nivel, s.estado, g.numero as guiche,
                               s.emitida_em, s.chamada_em, s.finalizada_em,
                               (select string_agg(sv.nome, ' + ' order by sv.ordem)
                                  from senha_servico ss join servico sv on sv.id = ss.servico_id
                                 where ss.senha_id = s.id) as exames
                        from senha s
                        left join guiche g on g.id = s.guiche_id
                        where s.unidade_id = :unidadeId and s.data_ref between :de and :ate
                        order by s.emitida_em
                        """)
                .param("unidadeId", unidadeId).param("de", de).param("ate", ate)
                .query((linha, n) -> linhaDoCsv(linha))
                .list()
                .forEach(csv::append);
        return csv.toString();
    }

    private static String linhaDoCsv(ResultSet linha) throws SQLException {
        Timestamp emitida = linha.getTimestamp("emitida_em");
        Timestamp chamada = linha.getTimestamp("chamada_em");
        Timestamp finalizada = linha.getTimestamp("finalizada_em");
        String espera = chamada == null ? ""
                : String.valueOf(umaCasa((chamada.getTime() - emitida.getTime()) / 60000.0)).replace('.', ',');
        Object guiche = linha.getObject("guiche");
        return String.join(";",
                linha.getObject("data_ref", LocalDate.class).toString(),
                linha.getString("codigo"),
                Nivel.doCodigo(linha.getInt("nivel")).rotulo(),
                semSeparador(linha.getString("exames")),
                linha.getString("estado"),
                guiche == null ? "" : guiche.toString(),
                hora(emitida),
                hora(chamada),
                hora(finalizada),
                espera) + "\n";
    }

    private static String hora(Timestamp momento) {
        return momento == null ? "" : momento.toInstant().atZone(FusoHorario.ZONA).toLocalTime()
                .truncatedTo(ChronoUnit.SECONDS).format(HORA);
    }

    private static String semSeparador(String texto) {
        return texto == null ? "" : texto.replace(";", ",").replace("\n", " ");
    }

    private static void validarPeriodo(LocalDate de, LocalDate ate) {
        if (de == null || ate == null || ate.isBefore(de)) {
            throw new RequisicaoInvalidaException("Escolha um período válido.");
        }
        if (ChronoUnit.DAYS.between(de, ate) >= DIAS_NO_MAXIMO) {
            throw new RequisicaoInvalidaException("O período pode ter no máximo " + DIAS_NO_MAXIMO + " dias.");
        }
    }

    private static double umaCasa(double valor) {
        return Math.round(valor * 10) / 10.0;
    }

    private record Totais(long emitidas, long finalizadas, long ausentes, long canceladas, double espera,
                          double atendimento) {
    }
}
