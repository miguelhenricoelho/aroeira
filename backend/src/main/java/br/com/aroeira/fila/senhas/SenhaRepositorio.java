package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.filas.Serie;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SenhaRepositorio extends JpaRepository<Senha, Long> {

    /**
     * Pega e trava a próxima senha de uma série. SKIP LOCKED faz dois guichês chamando ao mesmo tempo
     * receberem senhas diferentes, sem esperar um pelo outro e sem chamar a mesma senha duas vezes.
     */
    @Query(value = """
            select id from senha
            where unidade_id = :unidadeId
              and data_ref = :dataRef
              and serie = :serie
              and estado = 'EMITIDA'
            order by nivel, emitida_em, id
            limit 1
            for update skip locked
            """, nativeQuery = true)
    Optional<Long> travarProxima(@Param("unidadeId") Long unidadeId,
                                 @Param("dataRef") LocalDate dataRef,
                                 @Param("serie") String serie);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Senha s where s.id = :id")
    Optional<Senha> travar(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Senha s where s.token = :token")
    Optional<Senha> travarPorToken(@Param("token") String token);

    long countByUnidadeIdAndDataRefAndSerieAndEstado(Long unidadeId, LocalDate dataRef, Serie serie,
                                                     EstadoSenha estado);

    /** Quantas senhas da mesma série estão antes desta na ordem de chamada. */
    @Query(value = """
            select count(*) from senha
            where unidade_id = :unidadeId
              and data_ref = :dataRef
              and serie = :serie
              and estado = 'EMITIDA'
              and (nivel < :nivel
                   or (nivel = :nivel and (emitida_em < :emitidaEm
                                           or (emitida_em = :emitidaEm and id < :id))))
            """, nativeQuery = true)
    long contarAFrenteNaSerie(@Param("unidadeId") Long unidadeId,
                              @Param("dataRef") LocalDate dataRef,
                              @Param("serie") String serie,
                              @Param("nivel") int nivel,
                              @Param("emitidaEm") Instant emitidaEm,
                              @Param("id") Long id);

    /** As próximas senhas na ordem em que um guichê sem regra especial chamaria. */
    @Query(value = """
            select * from senha
            where unidade_id = :unidadeId
              and data_ref = :dataRef
              and estado = 'EMITIDA'
            order by case when serie = 'P' then 0 else 1 end, nivel, emitida_em, id
            limit :limite
            """, nativeQuery = true)
    List<Senha> proximasNaFila(@Param("unidadeId") Long unidadeId,
                               @Param("dataRef") LocalDate dataRef,
                               @Param("limite") int limite);

    /** Tempo médio, em segundos, entre a chamada e o fim do atendimento. -1 quando ainda não há dados. */
    @Query(value = """
            select cast(coalesce(avg(extract(epoch from (finalizada_em - chamada_em))), -1) as double precision)
            from senha
            where unidade_id = :unidadeId
              and data_ref = :dataRef
              and estado = 'FINALIZADA'
              and finalizada_em > :desde
            """, nativeQuery = true)
    double mediaDeAtendimentoEmSegundos(@Param("unidadeId") Long unidadeId,
                                        @Param("dataRef") LocalDate dataRef,
                                        @Param("desde") Instant desde);

    Optional<Senha> findByToken(String token);

    Optional<Senha> findByUnidadeIdAndDataRefAndCodigoCurto(Long unidadeId, LocalDate dataRef, String codigoCurto);

    boolean existsByUnidadeIdAndDataRefAndCodigoCurto(Long unidadeId, LocalDate dataRef, String codigoCurto);

    /** Só o id: a entidade é carregada depois, já travada, para não trabalhar com um estado antigo. */
    @Query("select s.id from Senha s where s.unidadeId = :unidadeId and s.dataRef = :dataRef and s.codigo = :codigo")
    Optional<Long> idPorCodigo(@Param("unidadeId") Long unidadeId, @Param("dataRef") LocalDate dataRef,
                               @Param("codigo") String codigo);

    @Query("select s.id from Senha s where s.guicheId = :guicheId and s.estado in :estados")
    List<Long> idsNoGuiche(@Param("guicheId") Long guicheId, @Param("estados") Collection<EstadoSenha> estados);

    Optional<Senha> findFirstByGuicheIdAndEstadoIn(Long guicheId, Collection<EstadoSenha> estados);

    boolean existsByGuicheIdAndEstadoIn(Long guicheId, Collection<EstadoSenha> estados);

    List<Senha> findTop6ByUnidadeIdAndDataRefAndChamadaEmIsNotNullOrderByChamadaEmDesc(Long unidadeId,
                                                                                       LocalDate dataRef);

    List<Senha> findByDataRefBeforeAndEstadoIn(LocalDate dataRef, Collection<EstadoSenha> estados);

    List<Senha> findByUnidadeIdAndDataRefAndEstadoIn(Long unidadeId, LocalDate dataRef,
                                                     Collection<EstadoSenha> estados);
}
