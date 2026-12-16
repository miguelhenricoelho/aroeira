package br.com.aroeira.fila.guiches;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "guiche")
public class Guiche {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unidade_id", nullable = false)
    private Long unidadeId;

    @Column(nullable = false)
    private int numero;

    @Column(nullable = false)
    private boolean preferencial;

    @Column(nullable = false)
    private boolean ativo;

    protected Guiche() {
    }

    public Guiche(Long unidadeId, int numero, boolean preferencial) {
        this.unidadeId = unidadeId;
        this.numero = numero;
        this.preferencial = preferencial;
        this.ativo = true;
    }

    public void alterar(boolean ativo, boolean preferencial) {
        this.ativo = ativo;
        this.preferencial = preferencial;
    }

    public Long getId() {
        return id;
    }

    public Long getUnidadeId() {
        return unidadeId;
    }

    public int getNumero() {
        return numero;
    }

    public boolean isPreferencial() {
        return preferencial;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
