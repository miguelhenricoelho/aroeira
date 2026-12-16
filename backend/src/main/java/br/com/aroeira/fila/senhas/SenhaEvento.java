package br.com.aroeira.fila.senhas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Histórico de cada senha: quem chamou, de qual guichê e quando. Base dos relatórios e da intercalação. */
@Entity
@Table(name = "senha_evento")
public class SenhaEvento {

    public static final String EMITIDA = "EMITIDA";
    public static final String CHAMADA = "CHAMADA";
    public static final String CHAMADA_DE_NOVO = "CHAMADA_DE_NOVO";
    public static final String ATENDIMENTO = "ATENDIMENTO";
    public static final String FINALIZADA = "FINALIZADA";
    public static final String AUSENTE = "AUSENTE";
    public static final String CANCELADA = "CANCELADA";
    public static final String ENCERRADA_NO_FIM_DO_DIA = "ENCERRADA_NO_FIM_DO_DIA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "senha_id", nullable = false)
    private Long senhaId;

    @Column(nullable = false)
    private String tipo;

    @Column(name = "guiche_id")
    private Long guicheId;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected SenhaEvento() {
    }

    public SenhaEvento(Long senhaId, String tipo, Long guicheId, Long usuarioId, Instant criadoEm) {
        this.senhaId = senhaId;
        this.tipo = tipo;
        this.guicheId = guicheId;
        this.usuarioId = usuarioId;
        this.criadoEm = criadoEm;
    }

    public Long getId() {
        return id;
    }

    public Long getSenhaId() {
        return senhaId;
    }

    public String getTipo() {
        return tipo;
    }

    public Long getGuicheId() {
        return guicheId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
