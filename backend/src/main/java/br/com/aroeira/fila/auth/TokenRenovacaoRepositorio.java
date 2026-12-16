package br.com.aroeira.fila.auth;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRenovacaoRepositorio extends JpaRepository<TokenRenovacao, Long> {

    Optional<TokenRenovacao> findByHash(String hash);

    @Modifying
    @Query("update TokenRenovacao t set t.revogado = true where t.usuarioId = :usuarioId and t.revogado = false")
    int revogarTodosDoUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Query("delete from TokenRenovacao t where t.expiraEm < :limite")
    int apagarVencidos(@Param("limite") Instant limite);
}
