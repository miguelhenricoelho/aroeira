package br.com.aroeira.fila.admin;

import br.com.aroeira.fila.admin.VisoesDoAdmin.GuicheDoAdmin;
import br.com.aroeira.fila.admin.VisoesDoAdmin.UsuarioDoAdmin;
import br.com.aroeira.fila.auth.UsuarioLogado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminControlador {

    private final AdminServico servico;

    public AdminControlador(AdminServico servico) {
        this.servico = servico;
    }

    @GetMapping("/regra")
    public VisoesDoAdmin.Regra regra(@AuthenticationPrincipal Jwt jwt) {
        return servico.regra(UsuarioLogado.de(jwt).unidadeId());
    }

    @PutMapping("/regra")
    public VisoesDoAdmin.Regra alterarRegra(@Valid @RequestBody PedidosDoAdmin.Regra pedido,
                                            @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado admin = UsuarioLogado.de(jwt);
        return servico.alterarRegra(admin.unidadeId(), admin.id(), pedido);
    }

    @PutMapping("/senha-da-area")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocarSenhaDaArea(@Valid @RequestBody PedidosDoAdmin.SenhaDaArea pedido,
                                  @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado admin = UsuarioLogado.de(jwt);
        servico.trocarSenhaDaArea(admin.unidadeId(), admin.id(), pedido);
    }

    @GetMapping("/guiches")
    public List<GuicheDoAdmin> guiches(@AuthenticationPrincipal Jwt jwt) {
        return servico.guiches(UsuarioLogado.de(jwt).unidadeId());
    }

    @PostMapping("/guiches")
    @ResponseStatus(HttpStatus.CREATED)
    public GuicheDoAdmin criarGuiche(@Valid @RequestBody PedidosDoAdmin.NovoGuiche pedido,
                                     @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado admin = UsuarioLogado.de(jwt);
        return servico.criarGuiche(admin.unidadeId(), admin.id(), pedido);
    }

    @PutMapping("/guiches/{guicheId}")
    public GuicheDoAdmin alterarGuiche(@PathVariable Long guicheId,
                                       @Valid @RequestBody PedidosDoAdmin.AlteracaoDeGuiche pedido,
                                       @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado admin = UsuarioLogado.de(jwt);
        return servico.alterarGuiche(admin.unidadeId(), admin.id(), guicheId, pedido);
    }

    @GetMapping("/usuarios")
    public List<UsuarioDoAdmin> usuarios(@AuthenticationPrincipal Jwt jwt) {
        return servico.usuarios(UsuarioLogado.de(jwt).unidadeId());
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDoAdmin criarUsuario(@Valid @RequestBody PedidosDoAdmin.NovoUsuario pedido,
                                       @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado admin = UsuarioLogado.de(jwt);
        return servico.criarUsuario(admin.unidadeId(), admin.id(), pedido);
    }

    @PutMapping("/usuarios/{usuarioId}")
    public UsuarioDoAdmin alterarUsuario(@PathVariable Long usuarioId,
                                         @Valid @RequestBody PedidosDoAdmin.AlteracaoDeUsuario pedido,
                                         @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado admin = UsuarioLogado.de(jwt);
        return servico.alterarUsuario(admin.unidadeId(), admin.id(), usuarioId, pedido);
    }

    @PostMapping("/senhas/{codigo}/cancelar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelarSenha(@PathVariable String codigo, @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado admin = UsuarioLogado.de(jwt);
        servico.cancelarSenha(admin.unidadeId(), admin.id(), codigo);
    }
}
