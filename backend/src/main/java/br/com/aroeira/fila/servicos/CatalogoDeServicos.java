package br.com.aroeira.fila.servicos;

import br.com.aroeira.fila.filas.UnidadeRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogoDeServicos {

    private final UnidadeRepositorio unidades;
    private final ServicoRepositorio servicos;

    public CatalogoDeServicos(UnidadeRepositorio unidades, ServicoRepositorio servicos) {
        this.unidades = unidades;
        this.servicos = servicos;
    }

    public List<ServicoPublico> ativos(String unidadeSlug) {
        Long unidadeId = unidades.buscarPorSlug(unidadeSlug).getId();
        return servicos.findByUnidadeIdAndAtivoTrueOrderByOrdem(unidadeId).stream()
                .map(servico -> new ServicoPublico(servico.getCodigo(), servico.getNome()))
                .toList();
    }

    public record ServicoPublico(String codigo, String nome) {
    }
}
