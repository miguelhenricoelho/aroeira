package br.com.aroeira.fila.filas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Uma unidade da clínica, com a regra de prioridade em uso. A unidade "demo" é isolada da real. */
@Entity
@Table(name = "unidade")
public class Unidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private boolean demonstracao;

    @Enumerated(EnumType.STRING)
    @Column(name = "modo_prioridade", nullable = false)
    private ModoPrioridade modoPrioridade;

    @Column(name = "intercalar_a_cada", nullable = false)
    private int intercalarACada;

    @Column(name = "limite_fila_preferencial", nullable = false)
    private int limiteFilaPreferencial;

    @Column(name = "minutos_padrao_atendimento", nullable = false)
    private int minutosPadraoAtendimento;

    @Column(name = "senha_area_hash")
    private String senhaAreaHash;

    protected Unidade() {
    }

    public void alterarRegra(ModoPrioridade modo, int intercalarACada, int limiteFilaPreferencial,
                             int minutosPadraoAtendimento) {
        this.modoPrioridade = modo;
        this.intercalarACada = intercalarACada;
        this.limiteFilaPreferencial = limiteFilaPreferencial;
        this.minutosPadraoAtendimento = minutosPadraoAtendimento;
    }

    public void definirSenhaArea(String hash) {
        this.senhaAreaHash = hash;
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getNome() {
        return nome;
    }

    public boolean isDemonstracao() {
        return demonstracao;
    }

    public ModoPrioridade getModoPrioridade() {
        return modoPrioridade;
    }

    public int getIntercalarACada() {
        return intercalarACada;
    }

    public int getLimiteFilaPreferencial() {
        return limiteFilaPreferencial;
    }

    public int getMinutosPadraoAtendimento() {
        return minutosPadraoAtendimento;
    }

    public String getSenhaAreaHash() {
        return senhaAreaHash;
    }
}
