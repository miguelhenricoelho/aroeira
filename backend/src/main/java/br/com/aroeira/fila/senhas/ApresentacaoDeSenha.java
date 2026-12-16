package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.estimativa.EstimativaServico;
import br.com.aroeira.fila.estimativa.Posicao;
import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.guiches.Guiche;
import br.com.aroeira.fila.guiches.GuicheRepositorio;
import br.com.aroeira.fila.servicos.Servico;
import br.com.aroeira.fila.servicos.ServicoRepositorio;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/** Monta a visão pública de uma senha (posição, espera, guichê e nomes dos exames). */
@Component
public class ApresentacaoDeSenha {

    private final EstimativaServico estimativa;
    private final GuicheRepositorio guiches;
    private final ServicoRepositorio servicos;

    public ApresentacaoDeSenha(EstimativaServico estimativa, GuicheRepositorio guiches, ServicoRepositorio servicos) {
        this.estimativa = estimativa;
        this.guiches = guiches;
        this.servicos = servicos;
    }

    public SenhaPublica montar(Senha senha, Unidade unidade) {
        Posicao posicao = estimativa.posicaoDe(senha, unidade);
        Integer guiche = senha.getGuicheId() == null ? null
                : guiches.findById(senha.getGuicheId()).map(Guiche::getNumero).orElse(null);
        List<String> nomes = servicos.findAllById(senha.getServicos()).stream()
                .sorted(Comparator.comparingInt(Servico::getOrdem))
                .map(Servico::getNome)
                .toList();
        return new SenhaPublica(senha.getCodigo(), senha.getCodigoCurto(), senha.getToken(), unidade.getSlug(),
                senha.getEstado().name(), senha.getNivel().rotulo(), senha.getNivel().preferencial(),
                posicao.pessoasAFrente(), posicao.estimativa(), guiche, senha.getChamadas(), nomes,
                senha.getEmitidaEm());
    }
}
