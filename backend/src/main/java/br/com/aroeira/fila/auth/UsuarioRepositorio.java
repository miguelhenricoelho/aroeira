package br.com.aroeira.fila.auth;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUnidadeIdAndPapel(Long unidadeId, Papel papel);

    long countByUnidadeIdAndPapelAndAtivoTrue(Long unidadeId, Papel papel);

    List<Usuario> findByUnidadeIdOrderByNome(Long unidadeId);
}
