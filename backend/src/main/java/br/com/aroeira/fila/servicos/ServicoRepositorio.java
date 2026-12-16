package br.com.aroeira.fila.servicos;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepositorio extends JpaRepository<Servico, Long> {

    List<Servico> findByUnidadeIdOrderByOrdem(Long unidadeId);

    List<Servico> findByUnidadeIdAndAtivoTrueOrderByOrdem(Long unidadeId);

    List<Servico> findByUnidadeIdAndCodigoIn(Long unidadeId, Collection<String> codigos);
}
