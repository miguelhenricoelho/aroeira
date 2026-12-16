package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.global.NaoEncontradoException;
import br.com.aroeira.fila.global.RequisicaoInvalidaException;
import br.com.aroeira.fila.horario.HorarioServico;
import br.com.aroeira.fila.painel.Eventos;
import br.com.aroeira.fila.servicos.Servico;
import br.com.aroeira.fila.servicos.ServicoRepositorio;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SenhaServico {

    private static final int TENTATIVAS_DE_CODIGO_CURTO = 10;

    private final UnidadeRepositorio unidades;
    private final SenhaRepositorio senhas;
    private final SenhaEventoRepositorio eventos;
    private final ServicoRepositorio servicos;
    private final ContadorDeSenhas contador;
    private final GeradorDeCodigos gerador;
    private final HorarioServico horario;
    private final ApresentacaoDeSenha apresentacao;
    private final ApplicationEventPublisher publicador;
    private final Clock relogio;

    public SenhaServico(UnidadeRepositorio unidades, SenhaRepositorio senhas, SenhaEventoRepositorio eventos,
                        ServicoRepositorio servicos, ContadorDeSenhas contador, GeradorDeCodigos gerador,
                        HorarioServico horario, ApresentacaoDeSenha apresentacao,
                        ApplicationEventPublisher publicador, Clock relogio) {
        this.unidades = unidades;
        this.senhas = senhas;
        this.eventos = eventos;
        this.servicos = servicos;
        this.contador = contador;
        this.gerador = gerador;
        this.horario = horario;
        this.apresentacao = apresentacao;
        this.publicador = publicador;
        this.relogio = relogio;
    }

    @Transactional
    public SenhaPublica emitir(String unidadeSlug, PedidoDeSenha pedido) {
        Unidade unidade = unidades.buscarPorSlug(unidadeSlug);
        LocalDateTime agora = LocalDateTime.now(relogio);
        horario.exigirAberto(unidade, agora);
        Set<Long> servicosDaSenha = servicosValidos(unidade, pedido.servicos());

        LocalDate hoje = agora.toLocalDate();
        Instant momento = relogio.instant();
        int numero = contador.proximo(unidade.getId(), hoje, pedido.nivel().serie());
        Senha senha = new Senha(unidade.getId(), hoje, pedido.nivel(), numero, gerador.token(),
                codigoCurtoLivre(unidade.getId(), hoje), servicosDaSenha, momento);
        senhas.save(senha);
        eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.EMITIDA, null, null, momento));

        publicador.publishEvent(new Eventos.FilaAlterada(unidade.getSlug(), momento));
        return apresentacao.montar(senha, unidade);
    }

    @Transactional(readOnly = true)
    public SenhaPublica consultar(String token) {
        Senha senha = buscarPorToken(token);
        return apresentacao.montar(senha, unidades.buscar(senha.getUnidadeId()));
    }

    /** O código curto do papel vale só no dia em que a senha foi emitida. */
    @Transactional(readOnly = true)
    public TokenDaSenha buscarPorCodigoCurto(String unidadeSlug, String digitado) {
        String codigo = GeradorDeCodigos.normalizarCodigoCurto(digitado);
        if (!GeradorDeCodigos.codigoCurtoValido(codigo)) {
            throw new RequisicaoInvalidaException("O código tem 4 letras e números, como está no papel da senha.");
        }
        Unidade unidade = unidades.buscarPorSlug(unidadeSlug);
        return senhas.findByUnidadeIdAndDataRefAndCodigoCurto(unidade.getId(), LocalDate.now(relogio), codigo)
                .map(senha -> new TokenDaSenha(senha.getToken()))
                .orElseThrow(() -> new NaoEncontradoException(
                        "Não achamos uma senha de hoje com esse código. Confira as letras no papel."));
    }

    @Transactional
    public SenhaPublica cancelar(String token) {
        Senha travada = senhas.travarPorToken(token)
                .orElseThrow(() -> new NaoEncontradoException("Senha não encontrada. Confira o link ou o código."));
        Instant agora = relogio.instant();
        travada.cancelar(agora);
        eventos.save(new SenhaEvento(travada.getId(), SenhaEvento.CANCELADA, null, null, agora));
        Unidade unidade = unidades.buscar(travada.getUnidadeId());
        publicador.publishEvent(new Eventos.FilaAlterada(unidade.getSlug(), agora));
        publicador.publishEvent(new Eventos.SenhaAlterada(travada.getToken(), travada.getEstado(), null, agora));
        return apresentacao.montar(travada, unidade);
    }

    private Senha buscarPorToken(String token) {
        return senhas.findByToken(token)
                .orElseThrow(() -> new NaoEncontradoException("Senha não encontrada. Confira o link ou o código."));
    }

    private Set<Long> servicosValidos(Unidade unidade, List<String> codigos) {
        Set<String> pedidos = new HashSet<>(codigos);
        List<Servico> encontrados = servicos.findByUnidadeIdAndCodigoIn(unidade.getId(), pedidos).stream()
                .filter(Servico::isAtivo)
                .toList();
        if (encontrados.size() != pedidos.size()) {
            throw new RequisicaoInvalidaException("Algum exame escolhido não está disponível.");
        }
        return encontrados.stream().map(Servico::getId).collect(Collectors.toSet());
    }

    private String codigoCurtoLivre(Long unidadeId, LocalDate hoje) {
        for (int tentativa = 0; tentativa < TENTATIVAS_DE_CODIGO_CURTO; tentativa++) {
            String codigo = gerador.codigoCurto();
            if (!senhas.existsByUnidadeIdAndDataRefAndCodigoCurto(unidadeId, hoje, codigo)) {
                return codigo;
            }
        }
        throw new IllegalStateException("Não foi possível gerar um código curto livre");
    }
}
