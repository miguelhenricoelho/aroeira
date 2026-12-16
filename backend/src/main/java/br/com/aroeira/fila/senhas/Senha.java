package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.filas.Serie;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

/**
 * Uma senha do dia. Não guarda nome, CPF nem documento: só o nível de prioridade (LGPD).
 * As mudanças de estado ficam aqui dentro, para nenhuma camada pular uma etapa.
 */
@Entity
@Table(name = "senha")
public class Senha {

    public static final int MAXIMO_DE_CHAMADAS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unidade_id", nullable = false)
    private Long unidadeId;

    @Column(name = "data_ref", nullable = false)
    private LocalDate dataRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    private Serie serie;

    @Column(nullable = false)
    private int numero;

    @Column(nullable = false)
    private String codigo;

    @Convert(converter = ConversorDeNivel.class)
    @Column(nullable = false)
    private Nivel nivel;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(name = "codigo_curto", nullable = false)
    private String codigoCurto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoSenha estado;

    @Column(name = "emitida_em", nullable = false)
    private Instant emitidaEm;

    @Column(name = "chamada_em")
    private Instant chamadaEm;

    @Column(name = "atendimento_em")
    private Instant atendimentoEm;

    @Column(name = "finalizada_em")
    private Instant finalizadaEm;

    @Column(name = "ausente_em")
    private Instant ausenteEm;

    @Column(name = "cancelada_em")
    private Instant canceladaEm;

    @Column(nullable = false)
    private int chamadas;

    @Column(name = "guiche_id")
    private Long guicheId;

    @Column(name = "atendente_id")
    private Long atendenteId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "senha_servico", joinColumns = @JoinColumn(name = "senha_id"))
    @Column(name = "servico_id")
    private Set<Long> servicos = new HashSet<>();

    protected Senha() {
    }

    public Senha(Long unidadeId, LocalDate dataRef, Nivel nivel, int numero, String token,
                 String codigoCurto, Set<Long> servicos, Instant emitidaEm) {
        this.unidadeId = unidadeId;
        this.dataRef = dataRef;
        this.nivel = nivel;
        this.serie = nivel.serie();
        this.numero = numero;
        this.codigo = GeradorDeCodigos.codigoDaSenha(serie.name(), numero);
        this.token = token;
        this.codigoCurto = codigoCurto;
        this.servicos = new HashSet<>(servicos);
        this.estado = EstadoSenha.EMITIDA;
        // O banco guarda microssegundos; truncar aqui deixa a comparação de ordem exata.
        this.emitidaEm = emitidaEm.truncatedTo(ChronoUnit.MICROS);
    }

    public void chamar(Long guicheId, Long atendenteId, Instant agora) {
        if (estado != EstadoSenha.EMITIDA) {
            throw new SenhaJaChamadaException(codigo);
        }
        this.estado = EstadoSenha.CHAMADA;
        this.guicheId = guicheId;
        this.atendenteId = atendenteId;
        this.chamadaEm = agora;
        this.chamadas = 1;
    }

    public void chamarDeNovo() {
        exigir(EstadoSenha.CHAMADA, "Só dá para chamar de novo uma senha que está chamada.");
        if (chamadas >= MAXIMO_DE_CHAMADAS) {
            throw new TransicaoInvalidaException("A senha " + codigo + " já foi chamada "
                    + MAXIMO_DE_CHAMADAS + " vezes. Marque como ausente.");
        }
        this.chamadas++;
    }

    public void iniciarAtendimento(Instant agora) {
        exigir(EstadoSenha.CHAMADA, "Só dá para iniciar o atendimento de uma senha chamada.");
        this.estado = EstadoSenha.EM_ATENDIMENTO;
        this.atendimentoEm = agora;
    }

    public void finalizar(Instant agora) {
        if (estado == EstadoSenha.CHAMADA) {
            this.atendimentoEm = agora;
        } else {
            exigir(EstadoSenha.EM_ATENDIMENTO, "Só dá para finalizar uma senha que está no guichê.");
        }
        this.estado = EstadoSenha.FINALIZADA;
        this.finalizadaEm = agora;
    }

    public void marcarAusente(Instant agora) {
        exigir(EstadoSenha.CHAMADA, "Só dá para marcar como ausente uma senha chamada que não apareceu.");
        this.estado = EstadoSenha.AUSENTE;
        this.ausenteEm = agora;
    }

    public void cancelar(Instant agora) {
        exigir(EstadoSenha.EMITIDA, "Só dá para cancelar uma senha que ainda não foi chamada.");
        this.estado = EstadoSenha.CANCELADA;
        this.canceladaEm = agora;
    }

    /** Fim do dia: o que ficou aberto é encerrado para a numeração recomeçar limpa. */
    public void encerrarNoFimDoDia(Instant agora) {
        if (estado.encerrada()) {
            return;
        }
        this.estado = EstadoSenha.CANCELADA;
        this.canceladaEm = agora;
    }

    private void exigir(EstadoSenha esperado, String mensagem) {
        if (estado != esperado) {
            throw new TransicaoInvalidaException(mensagem);
        }
    }

    public boolean noGuiche() {
        return EstadoSenha.NO_GUICHE.contains(estado);
    }

    public Long getId() {
        return id;
    }

    public Long getUnidadeId() {
        return unidadeId;
    }

    public LocalDate getDataRef() {
        return dataRef;
    }

    public Serie getSerie() {
        return serie;
    }

    public int getNumero() {
        return numero;
    }

    public String getCodigo() {
        return codigo;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public String getToken() {
        return token;
    }

    public String getCodigoCurto() {
        return codigoCurto;
    }

    public EstadoSenha getEstado() {
        return estado;
    }

    public Instant getEmitidaEm() {
        return emitidaEm;
    }

    public Instant getChamadaEm() {
        return chamadaEm;
    }

    public Instant getAtendimentoEm() {
        return atendimentoEm;
    }

    public Instant getFinalizadaEm() {
        return finalizadaEm;
    }

    public int getChamadas() {
        return chamadas;
    }

    public Long getGuicheId() {
        return guicheId;
    }

    public Long getAtendenteId() {
        return atendenteId;
    }

    public Set<Long> getServicos() {
        return Set.copyOf(servicos);
    }
}
