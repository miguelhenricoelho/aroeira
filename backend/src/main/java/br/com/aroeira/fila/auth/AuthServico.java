package br.com.aroeira.fila.auth;

import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.global.AcessoNegadoException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Entrada da equipe em duas etapas: a senha da área (compartilhada, abre o formulário) e o login
 * pessoal. O token de renovação gira a cada uso; se um token já usado aparecer de novo, todas as
 * sessões daquela pessoa caem.
 */
@Service
public class AuthServico {

    static final Duration VALIDADE_DA_RENOVACAO = Duration.ofHours(12);
    private static final int BYTES_DA_RENOVACAO = 32;
    private static final String CREDENCIAIS_ERRADAS = "E-mail ou senha incorretos.";

    private final UnidadeRepositorio unidades;
    private final UsuarioRepositorio usuarios;
    private final TokenRenovacaoRepositorio renovacoes;
    private final EmissorDeTokens emissor;
    private final PasswordEncoder codificador;
    private final SecureRandom aleatorio;
    private final Clock relogio;
    private final String hashFalso;

    public AuthServico(UnidadeRepositorio unidades, UsuarioRepositorio usuarios, TokenRenovacaoRepositorio renovacoes,
                       EmissorDeTokens emissor, PasswordEncoder codificador, SecureRandom aleatorio, Clock relogio) {
        this.unidades = unidades;
        this.usuarios = usuarios;
        this.renovacoes = renovacoes;
        this.emissor = emissor;
        this.codificador = codificador;
        this.aleatorio = aleatorio;
        this.relogio = relogio;
        // Compara com um hash qualquer quando o e-mail não existe, para o tempo de resposta não entregar isso.
        this.hashFalso = codificador.encode("senha-que-nao-pertence-a-ninguem");
    }

    @Transactional(readOnly = true)
    public String entrarNaArea(String unidadeSlug, String senha) {
        Unidade unidade = unidades.findBySlug(unidadeSlug)
                .filter(u -> !u.isDemonstracao() && u.getSenhaAreaHash() != null)
                .orElseThrow(() -> new AcessoNegadoException("Senha da área incorreta."));
        if (!codificador.matches(senha, unidade.getSenhaAreaHash())) {
            throw new AcessoNegadoException("Senha da área incorreta.");
        }
        return emissor.area(unidade);
    }

    public boolean areaLiberada(String passe) {
        if (passe == null || passe.isBlank()) {
            return false;
        }
        try {
            emissor.unidadeDaArea(passe);
            return true;
        } catch (AcessoNegadoException e) {
            return false;
        }
    }

    @Transactional
    public Sessao entrar(String passeDaArea, String email, String senha) {
        if (passeDaArea == null || passeDaArea.isBlank()) {
            throw new AcessoNegadoException("Digite primeiro a senha da área da equipe.");
        }
        Long unidadeId = emissor.unidadeDaArea(passeDaArea);
        Optional<Usuario> encontrado = usuarios.findByEmailIgnoreCase(email.trim());
        boolean senhaCerta = codificador.matches(senha, encontrado.map(Usuario::getSenhaHash).orElse(hashFalso));
        Usuario usuario = encontrado
                .filter(u -> senhaCerta && u.isAtivo() && u.getUnidadeId().equals(unidadeId))
                .orElseThrow(() -> new AcessoNegadoException(CREDENCIAIS_ERRADAS));
        return novaSessao(usuario);
    }

    @Transactional(noRollbackFor = AcessoNegadoException.class)
    public Sessao renovar(String tokenDeRenovacao) {
        if (tokenDeRenovacao == null || tokenDeRenovacao.isBlank()) {
            throw new AcessoNegadoException("Sua sessão terminou. Entre de novo.");
        }
        TokenRenovacao guardado = renovacoes.findByHash(hash(tokenDeRenovacao))
                .orElseThrow(() -> new AcessoNegadoException("Sua sessão terminou. Entre de novo."));
        if (guardado.isRevogado()) {
            renovacoes.revogarTodosDoUsuario(guardado.getUsuarioId());
            throw new AcessoNegadoException("Sua sessão terminou. Entre de novo.");
        }
        if (!guardado.valido(relogio.instant())) {
            throw new AcessoNegadoException("Sua sessão terminou. Entre de novo.");
        }
        Usuario usuario = usuarios.findById(guardado.getUsuarioId())
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new AcessoNegadoException("Sua sessão terminou. Entre de novo."));
        guardado.revogar();
        return novaSessao(usuario);
    }

    @Transactional
    public void sair(String tokenDeRenovacao) {
        if (tokenDeRenovacao == null || tokenDeRenovacao.isBlank()) {
            return;
        }
        renovacoes.findByHash(hash(tokenDeRenovacao)).ifPresent(TokenRenovacao::revogar);
    }

    @Scheduled(cron = "0 30 3 * * *", zone = "America/Fortaleza")
    @Transactional
    public void apagarRenovacoesVencidas() {
        renovacoes.apagarVencidos(relogio.instant().minus(Duration.ofDays(1)));
    }

    private Sessao novaSessao(Usuario usuario) {
        EmissorDeTokens.TokenDeAcesso acesso = emissor.acesso(usuario);
        byte[] bytes = new byte[BYTES_DA_RENOVACAO];
        aleatorio.nextBytes(bytes);
        String renovacao = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant agora = relogio.instant();
        renovacoes.save(new TokenRenovacao(usuario.getId(), hash(renovacao), agora.plus(VALIDADE_DA_RENOVACAO), agora));
        return new Sessao(acesso.valor(), acesso.expiraEm(),
                new Sessao.Pessoa(usuario.getId(), usuario.getNome(), usuario.getPapel().name()),
                renovacao);
    }

    static String hash(String valor) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumo);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    public record Sessao(String tokenDeAcesso, Instant expiraEm, Pessoa usuario, String tokenDeRenovacao) {

        public record Pessoa(Long id, String nome, String papel) {
        }
    }
}
