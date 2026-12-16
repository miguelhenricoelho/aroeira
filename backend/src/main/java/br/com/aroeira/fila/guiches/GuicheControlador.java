package br.com.aroeira.fila.guiches;

import br.com.aroeira.fila.auth.UsuarioLogado;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.PainelDaEquipe;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.SenhaNoGuiche;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Ações do guichê. Cada uma age sobre a senha que está no guichê agora. */
@RestController
@RequestMapping("/api/equipe")
public class GuicheControlador {

    private final GuicheServico servico;

    public GuicheControlador(GuicheServico servico) {
        this.servico = servico;
    }

    @GetMapping("/painel")
    public PainelDaEquipe painel(@AuthenticationPrincipal Jwt jwt) {
        return servico.painel(UsuarioLogado.de(jwt).unidadeId());
    }

    @PostMapping("/guiches/{guicheId}/chamar")
    public SenhaNoGuiche chamar(@PathVariable Long guicheId, @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado usuario = UsuarioLogado.de(jwt);
        return servico.chamarProxima(usuario.unidadeId(), guicheId, usuario.id());
    }

    @PostMapping("/guiches/{guicheId}/chamar-de-novo")
    public SenhaNoGuiche chamarDeNovo(@PathVariable Long guicheId, @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado usuario = UsuarioLogado.de(jwt);
        return servico.chamarDeNovo(usuario.unidadeId(), guicheId, usuario.id());
    }

    @PostMapping("/guiches/{guicheId}/iniciar")
    public SenhaNoGuiche iniciar(@PathVariable Long guicheId, @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado usuario = UsuarioLogado.de(jwt);
        return servico.iniciarAtendimento(usuario.unidadeId(), guicheId, usuario.id());
    }

    @PostMapping("/guiches/{guicheId}/finalizar")
    public SenhaNoGuiche finalizar(@PathVariable Long guicheId, @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado usuario = UsuarioLogado.de(jwt);
        return servico.finalizar(usuario.unidadeId(), guicheId, usuario.id());
    }

    @PostMapping("/guiches/{guicheId}/ausente")
    public SenhaNoGuiche ausente(@PathVariable Long guicheId, @AuthenticationPrincipal Jwt jwt) {
        UsuarioLogado usuario = UsuarioLogado.de(jwt);
        return servico.marcarAusente(usuario.unidadeId(), guicheId, usuario.id());
    }
}
