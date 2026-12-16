package br.com.aroeira.fila.guiches;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GuicheRepositorio extends JpaRepository<Guiche, Long> {

    List<Guiche> findByUnidadeIdOrderByNumero(Long unidadeId);

    Optional<Guiche> findByUnidadeIdAndNumero(Long unidadeId, int numero);

    boolean existsByUnidadeIdAndNumero(Long unidadeId, int numero);

    long countByUnidadeIdAndAtivoTrue(Long unidadeId);

    /** Trava o guichê: duas chamadas do mesmo guichê ao mesmo tempo viram uma fila, não um conflito. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Guiche g where g.id = :id and g.unidadeId = :unidadeId")
    Optional<Guiche> travar(@Param("id") Long id, @Param("unidadeId") Long unidadeId);
}
