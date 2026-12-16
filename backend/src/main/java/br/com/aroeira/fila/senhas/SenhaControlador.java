package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.global.LimiteDeTentativas;
import br.com.aroeira.fila.global.Requisicoes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Rotas públicas: o totem emite, e quem tem o papel acompanha pelo link ou pelo código curto. */
@RestController
@RequestMapping("/api/publico")
public class SenhaControlador {

    private static final Duration UM_MINUTO = Duration.ofMinutes(1);
    private static final int EMISSOES_POR_MINUTO = 60;
    private static final int BUSCAS_DE_CODIGO_POR_MINUTO = 10;

    private final SenhaServico servico;
    private final LimiteDeTentativas limite;

    public SenhaControlador(SenhaServico servico, LimiteDeTentativas limite) {
        this.servico = servico;
        this.limite = limite;
    }

    @PostMapping("/{unidade}/senhas")
    @ResponseStatus(HttpStatus.CREATED)
    public SenhaPublica emitir(@PathVariable String unidade, @Valid @RequestBody PedidoDeSenha pedido,
                               HttpServletRequest requisicao) {
        limite.registrar("emitir:" + Requisicoes.ip(requisicao), EMISSOES_POR_MINUTO, UM_MINUTO);
        return servico.emitir(unidade, pedido);
    }

    @GetMapping("/{unidade}/senhas/codigo/{codigo}")
    public TokenDaSenha buscarPorCodigo(@PathVariable String unidade, @PathVariable String codigo,
                                        HttpServletRequest requisicao) {
        limite.registrar("codigo:" + Requisicoes.ip(requisicao), BUSCAS_DE_CODIGO_POR_MINUTO, UM_MINUTO);
        return servico.buscarPorCodigoCurto(unidade, codigo);
    }

    @GetMapping("/senhas/{token}")
    public SenhaPublica consultar(@PathVariable String token) {
        return servico.consultar(token);
    }

    @PostMapping("/senhas/{token}/cancelar")
    public SenhaPublica cancelar(@PathVariable String token) {
        return servico.cancelar(token);
    }
}
