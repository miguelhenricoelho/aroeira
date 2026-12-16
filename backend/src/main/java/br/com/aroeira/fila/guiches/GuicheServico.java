package br.com.aroeira.fila.guiches;

import br.com.aroeira.fila.filas.RegraPrioridade;
import br.com.aroeira.fila.filas.Serie;
import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.global.NaoEncontradoException;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.GuicheComSenha;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.PainelDaEquipe;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.SenhaNaFila;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.SenhaNoGuiche;
import br.com.aroeira.fila.painel.Eventos;
import br.com.aroeira.fila.senhas.EstadoSenha;
import br.com.aroeira.fila.senhas.Senha;
import br.com.aroeira.fila.senhas.SenhaEvento;
import br.com.aroeira.fila.senhas.SenhaEventoRepositorio;
import br.com.aroeira.fila.senhas.SenhaRepositorio;
import br.com.aroeira.fila.servicos.Servico;
import br.com.aroeira.fila.servicos.ServicoRepositorio;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * O trabalho do guichê. Toda ação começa travando a linha do guichê, então dois cliques no mesmo
 * guichê viram uma fila; e a próxima senha é travada com SKIP LOCKED, então dois guichês nunca
 * chamam a mesma pessoa.
 */
@Service
public class GuicheServico {

    private static final int PROXIMAS_NA_TELA = 8;

    private final UnidadeRepositorio unidades;
    private final GuicheRepositorio guiches;
    private final SenhaRepositorio senhas;
    private final SenhaEventoRepositorio eventos;
    private final ServicoRepositorio servicos;
    private final ApplicationEventPublisher publicador;
    private final Clock relogio;

    public GuicheServico(UnidadeRepositorio unidades, GuicheRepositorio guiches, SenhaRepositorio senhas,
                         SenhaEventoRepositorio eventos, ServicoRepositorio servicos,
                         ApplicationEventPublisher publicador, Clock relogio) {
        this.unidades = unidades;
        this.guiches = guiches;
        this.senhas = senhas;
        this.eventos = eventos;
        this.servicos = servicos;
        this.publicador = publicador;
        this.relogio = relogio;
    }

    @Transactional
    public SenhaNoGuiche chamarProxima(Long unidadeId, Long guicheId, Long atendenteId) {
        Guiche guiche = travarGuiche(unidadeId, guicheId);
        if (!guiche.isAtivo()) {
            throw new GuicheInativoException(guiche.getNumero());
        }
        Optional<Senha> atual = senhas.findFirstByGuicheIdAndEstadoIn(guicheId, EstadoSenha.NO_GUICHE);
        if (atual.isPresent()) {
            throw new GuicheOcupadoException(atual.get().getCodigo());
        }

        Unidade unidade = unidades.buscar(unidadeId);
        LocalDate hoje = LocalDate.now(relogio);
        List<Serie> ordem = RegraPrioridade.ordemDeChamada(
                unidade.getModoPrioridade(),
                guiche.isPreferencial(),
                (int) senhas.countByUnidadeIdAndDataRefAndSerieAndEstado(unidadeId, hoje, Serie.P, EstadoSenha.EMITIDA),
                (int) eventos.contarNormaisDesdeUltimaPreferencial(guicheId, hoje),
                unidade.getIntercalarACada(),
                unidade.getLimiteFilaPreferencial());

        Long senhaId = ordem.stream()
                .map(serie -> senhas.travarProxima(unidadeId, hoje, serie.name()))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(FilaVaziaException::new);

        Senha senha = senhas.findById(senhaId).orElseThrow();
        Instant agora = relogio.instant();
        senha.chamar(guicheId, atendenteId, agora);
        eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.CHAMADA, guicheId, atendenteId, agora));

        publicador.publishEvent(new Eventos.SenhaChamada(unidade.getSlug(), senha.getCodigo(), guiche.getNumero(),
                senha.getNivel().preferencial(), senha.getChamadas(), agora));
        publicador.publishEvent(new Eventos.FilaAlterada(unidade.getSlug(), agora));
        avisarSenha(senha, guiche, agora);
        return visao(senha);
    }

    @Transactional
    public SenhaNoGuiche chamarDeNovo(Long unidadeId, Long guicheId, Long atendenteId) {
        Guiche guiche = travarGuiche(unidadeId, guicheId);
        Senha senha = senhaNoGuiche(guicheId);
        Instant agora = relogio.instant();
        senha.chamarDeNovo();
        eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.CHAMADA_DE_NOVO, guicheId, atendenteId, agora));
        publicador.publishEvent(new Eventos.SenhaChamada(slug(unidadeId), senha.getCodigo(), guiche.getNumero(),
                senha.getNivel().preferencial(), senha.getChamadas(), agora));
        avisarSenha(senha, guiche, agora);
        return visao(senha);
    }

    @Transactional
    public SenhaNoGuiche iniciarAtendimento(Long unidadeId, Long guicheId, Long atendenteId) {
        Guiche guiche = travarGuiche(unidadeId, guicheId);
        Senha senha = senhaNoGuiche(guicheId);
        Instant agora = relogio.instant();
        senha.iniciarAtendimento(agora);
        eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.ATENDIMENTO, guicheId, atendenteId, agora));
        avisarSenha(senha, guiche, agora);
        return visao(senha);
    }

    @Transactional
    public SenhaNoGuiche finalizar(Long unidadeId, Long guicheId, Long atendenteId) {
        Guiche guiche = travarGuiche(unidadeId, guicheId);
        Senha senha = senhaNoGuiche(guicheId);
        Instant agora = relogio.instant();
        senha.finalizar(agora);
        eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.FINALIZADA, guicheId, atendenteId, agora));
        avisarSenha(senha, guiche, agora);
        publicador.publishEvent(new Eventos.FilaAlterada(slug(unidadeId), agora));
        return visao(senha);
    }

    @Transactional
    public SenhaNoGuiche marcarAusente(Long unidadeId, Long guicheId, Long atendenteId) {
        Guiche guiche = travarGuiche(unidadeId, guicheId);
        Senha senha = senhaNoGuiche(guicheId);
        Instant agora = relogio.instant();
        senha.marcarAusente(agora);
        eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.AUSENTE, guicheId, atendenteId, agora));
        avisarSenha(senha, guiche, agora);
        publicador.publishEvent(new Eventos.FilaAlterada(slug(unidadeId), agora));
        return visao(senha);
    }

    @Transactional(readOnly = true)
    public PainelDaEquipe painel(Long unidadeId) {
        Unidade unidade = unidades.buscar(unidadeId);
        LocalDate hoje = LocalDate.now(relogio);
        List<Guiche> daUnidade = guiches.findByUnidadeIdOrderByNumero(unidadeId);
        Map<Long, Senha> porGuiche = senhas
                .findByUnidadeIdAndDataRefAndEstadoIn(unidadeId, hoje, EstadoSenha.NO_GUICHE).stream()
                .collect(Collectors.toMap(Senha::getGuicheId, Function.identity(), (a, b) -> a));

        List<GuicheComSenha> comSenha = daUnidade.stream()
                .map(guiche -> new GuicheComSenha(guiche.getId(), guiche.getNumero(), guiche.isPreferencial(),
                        guiche.isAtivo(), Optional.ofNullable(porGuiche.get(guiche.getId())).map(this::visao).orElse(null)))
                .toList();
        List<SenhaNaFila> proximas = senhas.proximasNaFila(unidadeId, hoje, PROXIMAS_NA_TELA).stream()
                .map(senha -> new SenhaNaFila(senha.getCodigo(), senha.getNivel().rotulo(),
                        senha.getNivel().preferencial(), nomesDosServicos(senha.getServicos()), senha.getEmitidaEm()))
                .toList();

        return new PainelDaEquipe(unidade.getModoPrioridade().name(),
                senhas.countByUnidadeIdAndDataRefAndSerieAndEstado(unidadeId, hoje, Serie.N, EstadoSenha.EMITIDA),
                senhas.countByUnidadeIdAndDataRefAndSerieAndEstado(unidadeId, hoje, Serie.P, EstadoSenha.EMITIDA),
                comSenha, proximas);
    }

    @Transactional(readOnly = true)
    public Guiche guichePorNumero(Long unidadeId, int numero) {
        return guiches.findByUnidadeIdAndNumero(unidadeId, numero)
                .orElseThrow(() -> new NaoEncontradoException("Guichê " + numero + " não existe."));
    }

    private Guiche travarGuiche(Long unidadeId, Long guicheId) {
        return guiches.travar(guicheId, unidadeId)
                .orElseThrow(() -> new NaoEncontradoException("Guichê não encontrado."));
    }

    private Senha senhaNoGuiche(Long guicheId) {
        Long id = senhas.idsNoGuiche(guicheId, EstadoSenha.NO_GUICHE).stream()
                .findFirst()
                .orElseThrow(GuicheLivreException::new);
        return senhas.travar(id).orElseThrow(GuicheLivreException::new);
    }

    private String slug(Long unidadeId) {
        return unidades.buscar(unidadeId).getSlug();
    }

    private void avisarSenha(Senha senha, Guiche guiche, Instant agora) {
        publicador.publishEvent(new Eventos.SenhaAlterada(senha.getToken(), senha.getEstado(), guiche.getNumero(), agora));
    }

    private SenhaNoGuiche visao(Senha senha) {
        return new SenhaNoGuiche(senha.getId(), senha.getCodigo(), senha.getNivel().rotulo(),
                senha.getNivel().preferencial(), senha.getEstado().name(), senha.getChamadas(),
                Senha.MAXIMO_DE_CHAMADAS, nomesDosServicos(senha.getServicos()), senha.getEmitidaEm(),
                senha.getChamadaEm());
    }

    private List<String> nomesDosServicos(Collection<Long> ids) {
        return servicos.findAllById(ids).stream()
                .sorted(Comparator.comparingInt(Servico::getOrdem))
                .map(Servico::getNome)
                .toList();
    }
}
