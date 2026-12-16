package br.com.aroeira.fila.estimativa;

import br.com.aroeira.fila.filas.ModoPrioridade;
import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.filas.Serie;
import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.guiches.GuicheRepositorio;
import br.com.aroeira.fila.senhas.EstadoSenha;
import br.com.aroeira.fila.senhas.Senha;
import br.com.aroeira.fila.senhas.SenhaRepositorio;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Calcula a posição e a espera. O tempo por atendimento vem da média real das últimas 2 horas;
 * sem dados ainda, usa o tempo padrão configurado no painel.
 */
@Service
@Transactional(readOnly = true)
public class EstimativaServico {

    private static final Duration JANELA_DA_MEDIA = Duration.ofHours(2);
    private static final double MINUTOS_MINIMOS = 1;
    private static final double MINUTOS_MAXIMOS = 60;

    private final SenhaRepositorio senhas;
    private final GuicheRepositorio guiches;
    private final Clock relogio;

    public EstimativaServico(SenhaRepositorio senhas, GuicheRepositorio guiches, Clock relogio) {
        this.senhas = senhas;
        this.guiches = guiches;
        this.relogio = relogio;
    }

    public Posicao posicaoDe(Senha senha, Unidade unidade) {
        if (senha.getEstado() != EstadoSenha.EMITIDA) {
            return Posicao.NENHUMA;
        }
        long naSerie = senhas.contarAFrenteNaSerie(unidade.getId(), senha.getDataRef(), senha.getSerie().name(),
                senha.getNivel().codigo(), senha.getEmitidaEm(), senha.getId());
        long aFrente = naSerie + preferenciaisQuePassamNaFrente(senha.getNivel(), unidade, senha.getDataRef());
        return new Posicao((int) aFrente, faixa(aFrente, unidade, senha.getDataRef()));
    }

    /** Para o site e o totem: quanto espera quem pegar uma senha agora. */
    public Posicao paraQuemChegaAgora(Unidade unidade, Nivel nivel) {
        LocalDate hoje = LocalDate.now(relogio);
        long mesmaSerie = senhas.countByUnidadeIdAndDataRefAndSerieAndEstado(unidade.getId(), hoje,
                nivel.serie(), EstadoSenha.EMITIDA);
        long aFrente = mesmaSerie + preferenciaisQuePassamNaFrente(nivel, unidade, hoje);
        return new Posicao((int) aFrente, faixa(aFrente, unidade, hoje));
    }

    public long aguardando(Unidade unidade, Serie serie) {
        return senhas.countByUnidadeIdAndDataRefAndSerieAndEstado(unidade.getId(), LocalDate.now(relogio), serie,
                EstadoSenha.EMITIDA);
    }

    /** No modo imediato, toda senha P aguardando é chamada antes de uma N. */
    private long preferenciaisQuePassamNaFrente(Nivel nivel, Unidade unidade, LocalDate dataRef) {
        if (nivel.preferencial() || unidade.getModoPrioridade() != ModoPrioridade.IMEDIATA) {
            return 0;
        }
        return senhas.countByUnidadeIdAndDataRefAndSerieAndEstado(unidade.getId(), dataRef, Serie.P,
                EstadoSenha.EMITIDA);
    }

    private Faixa faixa(long aFrente, Unidade unidade, LocalDate dataRef) {
        int guichesAtivos = (int) guiches.countByUnidadeIdAndAtivoTrue(unidade.getId());
        return CalculoEstimativa.calcular((int) aFrente, minutosPorAtendimento(unidade, dataRef), guichesAtivos);
    }

    private double minutosPorAtendimento(Unidade unidade, LocalDate dataRef) {
        Instant desde = relogio.instant().minus(JANELA_DA_MEDIA);
        double segundos = senhas.mediaDeAtendimentoEmSegundos(unidade.getId(), dataRef, desde);
        if (segundos < 0) {
            return unidade.getMinutosPadraoAtendimento();
        }
        return Math.clamp(segundos / 60.0, MINUTOS_MINIMOS, MINUTOS_MAXIMOS);
    }
}
