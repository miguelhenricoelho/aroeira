package br.com.aroeira.fila.filas;

import br.com.aroeira.fila.global.NaoEncontradoException;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadeRepositorio extends JpaRepository<Unidade, Long> {

    Optional<Unidade> findBySlug(String slug);

    default Unidade buscarPorSlug(String slug) {
        return findBySlug(slug).orElseThrow(() -> new NaoEncontradoException("Unidade não encontrada."));
    }

    default Unidade buscar(Long id) {
        return findById(id).orElseThrow(() -> new NaoEncontradoException("Unidade não encontrada."));
    }
}
