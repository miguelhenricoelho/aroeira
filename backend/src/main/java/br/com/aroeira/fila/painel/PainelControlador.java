package br.com.aroeira.fila.painel;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publico/{unidade}")
public class PainelControlador {

    private final PainelServico servico;

    public PainelControlador(PainelServico servico) {
        this.servico = servico;
    }

    @GetMapping("/painel")
    public PainelServico.PainelDaTv painel(@PathVariable String unidade) {
        return servico.painel(unidade);
    }

    @GetMapping("/situacao")
    public PainelServico.SituacaoAgora situacao(@PathVariable String unidade) {
        return servico.situacao(unidade);
    }
}
