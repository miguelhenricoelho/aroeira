package br.com.aroeira.fila.painel;

import br.com.aroeira.fila.estimativa.EstimativaServico;
import br.com.aroeira.fila.estimativa.Faixa;
import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.filas.Serie;
import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.guiches.Guiche;
import br.com.aroeira.fila.guiches.GuicheRepositorio;
import br.com.aroeira.fila.horario.HorarioServico;
import br.com.aroeira.fila.horario.SituacaoDoHorario;
import br.com.aroeira.fila.senhas.SenhaRepositorio;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Dados públicos: as últimas chamadas para a TV e a situação de agora para o site e o totem. */
@Service
@Transactional(readOnly = true)
public class PainelServico {

    private final UnidadeRepositorio unidades;
    private final SenhaRepositorio senhas;
    private final GuicheRepositorio guiches;
    private final HorarioServico horario;
    private final EstimativaServico estimativa;
    private final Clock relogio;

    public PainelServico(UnidadeRepositorio unidades, SenhaRepositorio senhas, GuicheRepositorio guiches,
                         HorarioServico horario, EstimativaServico estimativa, Clock relogio) {
        this.unidades = unidades;
        this.senhas = senhas;
        this.guiches = guiches;
        this.horario = horario;
        this.estimativa = estimativa;
        this.relogio = relogio;
    }

    public PainelDaTv painel(String unidadeSlug) {
        Unidade unidade = unidades.buscarPorSlug(unidadeSlug);
        Map<Long, Integer> numeros = guiches.findByUnidadeIdOrderByNumero(unidade.getId()).stream()
                .collect(Collectors.toMap(Guiche::getId, Guiche::getNumero));
        List<NotificadorTempoReal.ChamadaNoPainel> ultimas = senhas
                .findTop6ByUnidadeIdAndDataRefAndChamadaEmIsNotNullOrderByChamadaEmDesc(unidade.getId(),
                        LocalDate.now(relogio))
                .stream()
                .map(senha -> new NotificadorTempoReal.ChamadaNoPainel(senha.getCodigo(),
                        numeros.getOrDefault(senha.getGuicheId(), 0), senha.getNivel().preferencial(),
                        senha.getChamadas(), senha.getChamadaEm()))
                .toList();
        return new PainelDaTv(unidade.getNome(), ultimas);
    }

    public SituacaoAgora situacao(String unidadeSlug) {
        Unidade unidade = unidades.buscarPorSlug(unidadeSlug);
        SituacaoDoHorario situacao = horario.situacao(unidade, LocalDateTime.now(relogio));
        return new SituacaoAgora(
                situacao.estado().name(),
                situacao.fechaAs(),
                situacao.proximaAbertura(),
                estimativa.aguardando(unidade, Serie.N),
                estimativa.aguardando(unidade, Serie.P),
                estimativa.paraQuemChegaAgora(unidade, Nivel.NORMAL).estimativa(),
                estimativa.paraQuemChegaAgora(unidade, Nivel.PREFERENCIAL).estimativa(),
                guiches.countByUnidadeIdAndAtivoTrue(unidade.getId()));
    }

    public record PainelDaTv(String unidade, List<NotificadorTempoReal.ChamadaNoPainel> ultimas) {
    }

    public record SituacaoAgora(String estado, LocalDateTime fechaAs, LocalDateTime proximaAbertura,
                                long aguardandoNormal, long aguardandoPreferencial,
                                Faixa esperaNormal, Faixa esperaPreferencial, long guichesAtivos) {
    }
}
