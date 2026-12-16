package br.com.aroeira.fila.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Token de renovação. O banco guarda só o hash SHA-256; o valor fica no cookie HttpOnly. */
@Entity
@Table(name = "token_renovacao")
public class TokenRenovacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, unique = true)
    private String hash;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(nullable = false)
    private boolean revogado;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected TokenRenovacao() {
    }

    public TokenRenovacao(Long usuarioId, String hash, Instant expiraEm, Instant criadoEm) {
        this.usuarioId = usuarioId;
        this.hash = hash;
        this.expiraEm = expiraEm;
        this.criadoEm = criadoEm;
    }

    public boolean valido(Instant agora) {
        return !revogado && expiraEm.isAfter(agora);
    }

    public void revogar() {
        this.revogado = true;
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public boolean isRevogado() {
        return revogado;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }
}
