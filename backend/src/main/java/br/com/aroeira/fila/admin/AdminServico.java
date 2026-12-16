package br.com.aroeira.fila.admin;

import br.com.aroeira.fila.auth.Papel;
import br.com.aroeira.fila.auth.Usuario;
import br.com.aroeira.fila.auth.UsuarioRepositorio;
import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.global.NaoEncontradoException;
import br.com.aroeira.fila.global.RequisicaoInvalidaException;
import br.com.aroeira.fila.guiches.Guiche;
import br.com.aroeira.fila.guiches.GuicheRepositorio;
import br.com.aroeira.fila.painel.Eventos;
import br.com.aroeira.fila.senhas.Senha;
import br.com.aroeira.fila.senhas.SenhaEvento;
import br.com.aroeira.fila.senhas.SenhaEventoRepositorio;
import br.com.aroeira.fila.senhas.SenhaRepositorio;
import br.com.aroeira.fila.admin.VisoesDoAdmin.GuicheDoAdmin;
import br.com.aroeira.fila.admin.VisoesDoAdmin.UsuarioDoAdmin;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServico {

    private final UnidadeRepositorio unidades;
    private final GuicheRepositorio guiches;
    private final UsuarioRepositorio usuarios;
    private final SenhaRepositorio senhas;
    private final SenhaEventoRepositorio eventos;
    private final PasswordEncoder codificador;
    private final RegistroDeAcoes registro;
    private final ApplicationEventPublisher publicador;
    private final Clock relogio;

    public AdminServico(UnidadeRepositorio unidades, GuicheRepositorio guiches, UsuarioRepositorio usuarios,
                        SenhaRepositorio senhas, SenhaEventoRepositorio eventos, PasswordEncoder codificador,
                        RegistroDeAcoes registro, ApplicationEventPublisher publicador, Clock relogio) {
        this.unidades = unidades;
        this.guiches = guiches;
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.eventos = eventos;
        this.codificador = codificador;
        this.registro = registro;
        this.publicador = publicador;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public VisoesDoAdmin.Regra regra(Long unidadeId) {
        return visao(unidades.buscar(unidadeId));
    }

    @Transactional
    public VisoesDoAdmin.Regra alterarRegra(Long unidadeId, Long adminId, PedidosDoAdmin.Regra pedido) {
        Unidade unidade = unidades.buscar(unidadeId);
        unidade.alterarRegra(pedido.modo(), pedido.intercalarACada(), pedido.limiteFilaPreferencial(),
                pedido.minutosPadraoAtendimento());
        registro.registrar(adminId, "ALTERAR_REGRA", "modo=" + pedido.modo() + ", X=" + pedido.intercalarACada()
                + ", Y=" + pedido.limiteFilaPreferencial() + ", minutos=" + pedido.minutosPadraoAtendimento());
        return visao(unidade);
    }

    @Transactional
    public void trocarSenhaDaArea(Long unidadeId, Long adminId, PedidosDoAdmin.SenhaDaArea pedido) {
        unidades.buscar(unidadeId).definirSenhaArea(codificador.encode(pedido.senha()));
        registro.registrar(adminId, "TROCAR_SENHA_AREA", "senha da área trocada");
    }

    @Transactional(readOnly = true)
    public List<GuicheDoAdmin> guiches(Long unidadeId) {
        return guiches.findByUnidadeIdOrderByNumero(unidadeId).stream().map(AdminServico::visao).toList();
    }

    @Transactional
    public GuicheDoAdmin criarGuiche(Long unidadeId, Long adminId, PedidosDoAdmin.NovoGuiche pedido) {
        if (guiches.existsByUnidadeIdAndNumero(unidadeId, pedido.numero())) {
            throw new RequisicaoInvalidaException("Já existe o guichê " + pedido.numero() + ".");
        }
        Guiche guiche = guiches.save(new Guiche(unidadeId, pedido.numero(), pedido.preferencial()));
        registro.registrar(adminId, "CRIAR_GUICHE", "guichê " + guiche.getNumero());
        return visao(guiche);
    }

    @Transactional
    public GuicheDoAdmin alterarGuiche(Long unidadeId, Long adminId, Long guicheId,
                                       PedidosDoAdmin.AlteracaoDeGuiche pedido) {
        Guiche guiche = guiches.travar(guicheId, unidadeId)
                .orElseThrow(() -> new NaoEncontradoException("Guichê não encontrado."));
        guiche.alterar(pedido.ativo(), pedido.preferencial());
        registro.registrar(adminId, "ALTERAR_GUICHE", "guichê " + guiche.getNumero() + ": ativo="
                + pedido.ativo() + ", preferencial=" + pedido.preferencial());
        return visao(guiche);
    }

    @Transactional(readOnly = true)
    public List<UsuarioDoAdmin> usuarios(Long unidadeId) {
        return usuarios.findByUnidadeIdOrderByNome(unidadeId).stream().map(AdminServico::visao).toList();
    }

    @Transactional
    public UsuarioDoAdmin criarUsuario(Long unidadeId, Long adminId, PedidosDoAdmin.NovoUsuario pedido) {
        String email = pedido.email().trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new RequisicaoInvalidaException("Já existe alguém com esse e-mail.");
        }
        Usuario usuario = usuarios.save(new Usuario(unidadeId, pedido.nome().trim(), email,
                codificador.encode(pedido.senha()), pedido.papel(), relogio.instant()));
        registro.registrar(adminId, "CRIAR_USUARIO", email + " (" + pedido.papel() + ")");
        return visao(usuario);
    }

    @Transactional
    public UsuarioDoAdmin alterarUsuario(Long unidadeId, Long adminId, Long usuarioId,
                                         PedidosDoAdmin.AlteracaoDeUsuario pedido) {
        Usuario usuario = usuarios.findById(usuarioId)
                .filter(u -> u.getUnidadeId().equals(unidadeId))
                .orElseThrow(() -> new NaoEncontradoException("Pessoa não encontrada."));
        boolean deixaDeSerAdminAtivo = usuario.getPapel() == Papel.ADMIN && usuario.isAtivo()
                && (pedido.papel() != Papel.ADMIN || !pedido.ativo());
        if (deixaDeSerAdminAtivo && usuarios.countByUnidadeIdAndPapelAndAtivoTrue(unidadeId, Papel.ADMIN) <= 1) {
            throw new RequisicaoInvalidaException("A clínica precisa de pelo menos um administrador ativo.");
        }
        usuario.alterar(pedido.papel(), pedido.ativo());
        registro.registrar(adminId, "ALTERAR_USUARIO", usuario.getEmail() + ": papel=" + pedido.papel()
                + ", ativo=" + pedido.ativo());
        return visao(usuario);
    }

    @Transactional
    public void cancelarSenha(Long unidadeId, Long adminId, String codigo) {
        Unidade unidade = unidades.buscar(unidadeId);
        Senha senha = senhas.idPorCodigo(unidadeId, LocalDate.now(relogio), codigo.trim().toUpperCase(Locale.ROOT))
                .flatMap(senhas::travar)
                .orElseThrow(() -> new NaoEncontradoException("Não há senha " + codigo + " hoje."));
        Instant agora = relogio.instant();
        senha.cancelar(agora);
        eventos.save(new SenhaEvento(senha.getId(), SenhaEvento.CANCELADA, null, adminId, agora));
        registro.registrar(adminId, "CANCELAR_SENHA", senha.getCodigo());
        publicador.publishEvent(new Eventos.FilaAlterada(unidade.getSlug(), agora));
        publicador.publishEvent(new Eventos.SenhaAlterada(senha.getToken(), senha.getEstado(), null, agora));
    }

    private static VisoesDoAdmin.Regra visao(Unidade unidade) {
        return new VisoesDoAdmin.Regra(unidade.getModoPrioridade().name(), unidade.getIntercalarACada(),
                unidade.getLimiteFilaPreferencial(), unidade.getMinutosPadraoAtendimento());
    }

    private static GuicheDoAdmin visao(Guiche guiche) {
        return new GuicheDoAdmin(guiche.getId(), guiche.getNumero(), guiche.isPreferencial(), guiche.isAtivo());
    }

    private static UsuarioDoAdmin visao(Usuario usuario) {
        return new UsuarioDoAdmin(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPapel().name(),
                usuario.isAtivo(), usuario.getCriadoEm());
    }
}
