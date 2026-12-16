package br.com.aroeira.fila.auth;

import br.com.aroeira.fila.global.LimiteDeTentativas;
import br.com.aroeira.fila.global.Requisicoes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private static final Duration JANELA = Duration.ofMinutes(15);
    private static final int TENTATIVAS_POR_JANELA = 10;

    private final AuthServico servico;
    private final Cookies cookies;
    private final LimiteDeTentativas limite;

    public AuthControlador(AuthServico servico, Cookies cookies, LimiteDeTentativas limite) {
        this.servico = servico;
        this.cookies = cookies;
        this.limite = limite;
    }

    @GetMapping("/area")
    public EstadoDaArea estadoDaArea(@CookieValue(name = Cookies.AREA, required = false) String passe) {
        return new EstadoDaArea(servico.areaLiberada(passe));
    }

    @PostMapping("/area")
    public ResponseEntity<EstadoDaArea> entrarNaArea(@Valid @RequestBody PedidoDeArea pedido,
                                                     HttpServletRequest requisicao) {
        limite.registrar("area:" + Requisicoes.ip(requisicao), TENTATIVAS_POR_JANELA, JANELA);
        String passe = servico.entrarNaArea(pedido.unidade(), pedido.senha());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookies.area(passe).toString())
                .body(new EstadoDaArea(true));
    }

    @PostMapping("/entrar")
    public ResponseEntity<RespostaDeSessao> entrar(@CookieValue(name = Cookies.AREA, required = false) String passe,
                                                   @Valid @RequestBody PedidoDeEntrada pedido,
                                                   HttpServletRequest requisicao) {
        limite.registrar("entrar:" + Requisicoes.ip(requisicao), TENTATIVAS_POR_JANELA, JANELA);
        return comSessao(servico.entrar(passe, pedido.email(), pedido.senha()));
    }

    @PostMapping("/renovar")
    public ResponseEntity<RespostaDeSessao> renovar(
            @CookieValue(name = Cookies.RENOVACAO, required = false) String renovacao) {
        return comSessao(servico.renovar(renovacao));
    }

    @PostMapping("/sair")
    public ResponseEntity<Void> sair(@CookieValue(name = Cookies.RENOVACAO, required = false) String renovacao) {
        servico.sair(renovacao);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.apagar(Cookies.RENOVACAO).toString())
                .build();
    }

    private ResponseEntity<RespostaDeSessao> comSessao(AuthServico.Sessao sessao) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookies.renovacao(sessao.tokenDeRenovacao()).toString())
                .body(new RespostaDeSessao(sessao.tokenDeAcesso(), sessao.expiraEm(), sessao.usuario()));
    }

    public record PedidoDeArea(@NotBlank String unidade, @NotBlank @Size(max = 200) String senha) {
    }

    public record PedidoDeEntrada(@NotBlank @Email @Size(max = 160) String email,
                                  @NotBlank @Size(max = 200) String senha) {
    }

    public record EstadoDaArea(boolean liberada) {
    }

    /** O token de renovação vai só no cookie; o corpo leva o token de acesso, que fica na memória. */
    public record RespostaDeSessao(String tokenDeAcesso, Instant expiraEm, AuthServico.Sessao.Pessoa usuario) {
    }
}
