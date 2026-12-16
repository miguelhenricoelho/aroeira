package br.com.aroeira.fila.servicos;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publico/{unidade}/servicos")
public class ServicoControlador {

    private final CatalogoDeServicos catalogo;

    public ServicoControlador(CatalogoDeServicos catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping
    public List<CatalogoDeServicos.ServicoPublico> listar(@PathVariable String unidade) {
        return catalogo.ativos(unidade);
    }
}
