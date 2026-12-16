package br.com.aroeira.fila.demo;

import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.global.ErroDeNegocio;
import br.com.aroeira.fila.global.RequisicaoInvalidaException;
import br.com.aroeira.fila.guiches.GuicheServico;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.GuicheComSenha;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.PainelDaEquipe;
import br.com.aroeira.fila.senhas.PedidoDeSenha;
import br.com.aroeira.fila.senhas.SenhaServico;
import br.com.aroeira.fila.servicos.CatalogoDeServicos;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Modo demonstração: gera chegadas e opera os guichês 2 e 3 sozinho. O guichê 1 fica para quem
 * está testando. O tempo corre em 1×, 5× ou 20×; o simulador desliga sozinho depois de 20 minutos.
 */
@Component
public class Simulador {

    static final String UNIDADE = "demo";
    static final Set<Integer> VELOCIDADES = Set.of(1, 5, 20);
    static final int GUICHE_DE_QUEM_TESTA = 1;
    static final int SENHAS_NO_PICO = 25;
    private static final Duration DESLIGA_SOZINHO_APOS = Duration.ofMinutes(20);
    private static final double SEGUNDOS_ATE_INICIAR = 10;
    private static final double CHANCE_DE_AUSENCIA = 0.05;

    private static final Logger log = LoggerFactory.getLogger(Simulador.class);

    private final SenhaServico senhas;
    private final GuicheServico guiches;
    private final CatalogoDeServicos catalogo;
    private final UnidadeRepositorio unidades;
    private final LimpezaDaDemonstracao limpeza;
    private final Clock relogio;

    private boolean ativo;
    private int velocidade = 1;
    private double tempo;
    private double proximaChegada;
    private Instant ligadoEm;
    private final Map<Long, Etapa> etapas = new HashMap<>();

    public Simulador(SenhaServico senhas, GuicheServico guiches, CatalogoDeServicos catalogo,
                     UnidadeRepositorio unidades, LimpezaDaDemonstracao limpeza, Clock relogio) {
        this.senhas = senhas;
        this.guiches = guiches;
        this.catalogo = catalogo;
        this.unidades = unidades;
        this.limpeza = limpeza;
        this.relogio = relogio;
    }

    public synchronized EstadoDoSimulador estado() {
        return new EstadoDoSimulador(ativo, velocidade, GUICHE_DE_QUEM_TESTA);
    }

    public synchronized EstadoDoSimulador configurar(boolean ligar, int novaVelocidade) {
        if (!VELOCIDADES.contains(novaVelocidade)) {
            throw new RequisicaoInvalidaException("A velocidade pode ser 1, 5 ou 20.");
        }
        this.velocidade = novaVelocidade;
        if (ligar && !ativo) {
            this.tempo = 0;
            this.proximaChegada = 0;
            this.etapas.clear();
        }
        this.ativo = ligar;
        this.ligadoEm = relogio.instant();
        return estado();
    }

    /** "Simular o pico das 6h": chegam 25 pessoas de uma vez. */
    public synchronized int simularPico() {
        List<String> codigos = codigosDosExames();
        for (int i = 0; i < SENHAS_NO_PICO; i++) {
            senhas.emitir(UNIDADE, pedidoAleatorio(codigos));
        }
        return SENHAS_NO_PICO;
    }

    public synchronized void reiniciar() {
        this.ativo = false;
        this.etapas.clear();
        limpeza.limpar();
    }

    @Scheduled(fixedDelay = 1000)
    public synchronized void passo() {
        if (!ativo) {
            return;
        }
        if (Duration.between(ligadoEm, relogio.instant()).compareTo(DESLIGA_SOZINHO_APOS) > 0) {
            ativo = false;
            return;
        }
        tempo += velocidade;
        chegadas();
        operarGuiches();
    }

    private void chegadas() {
        List<String> codigos = codigosDosExames();
        while (proximaChegada <= tempo) {
            senhas.emitir(UNIDADE, pedidoAleatorio(codigos));
            proximaChegada += ThreadLocalRandom.current().nextDouble(12, 40);
        }
    }

    private void operarGuiches() {
        Long unidadeId = unidades.buscarPorSlug(UNIDADE).getId();
        PainelDaEquipe painel = guiches.painel(unidadeId);
        for (GuicheComSenha guiche : painel.guiches()) {
            if (guiche.numero() == GUICHE_DE_QUEM_TESTA || !guiche.ativo()) {
                continue;
            }
            try {
                avancar(unidadeId, guiche);
            } catch (ErroDeNegocio esperado) {
                log.debug("Simulador: guichê {} não avançou: {}", guiche.numero(), esperado.getMessage());
            }
        }
    }

    private void avancar(Long unidadeId, GuicheComSenha guiche) {
        Etapa etapa = etapas.computeIfAbsent(guiche.id(), id -> new Etapa(tempo, duracaoAleatoria()));
        if (guiche.senha() == null) {
            guiches.chamarProxima(unidadeId, guiche.id(), null);
            etapas.put(guiche.id(), new Etapa(tempo, duracaoAleatoria()));
            return;
        }
        double passou = tempo - etapa.desde();
        switch (guiche.senha().estado()) {
            case "CHAMADA" -> {
                if (passou >= SEGUNDOS_ATE_INICIAR) {
                    if (ThreadLocalRandom.current().nextDouble() < CHANCE_DE_AUSENCIA) {
                        guiches.marcarAusente(unidadeId, guiche.id(), null);
                    } else {
                        guiches.iniciarAtendimento(unidadeId, guiche.id(), null);
                    }
                    etapas.put(guiche.id(), new Etapa(tempo, etapa.duracao()));
                }
            }
            case "EM_ATENDIMENTO" -> {
                if (passou >= etapa.duracao()) {
                    guiches.finalizar(unidadeId, guiche.id(), null);
                    etapas.put(guiche.id(), new Etapa(tempo, duracaoAleatoria()));
                }
            }
            default -> log.debug("Simulador: estado inesperado {}", guiche.senha().estado());
        }
    }

    private List<String> codigosDosExames() {
        return catalogo.ativos(UNIDADE).stream().map(CatalogoDeServicos.ServicoPublico::codigo).toList();
    }

    private static PedidoDeSenha pedidoAleatorio(List<String> codigos) {
        double sorteio = ThreadLocalRandom.current().nextDouble();
        Nivel nivel;
        if (sorteio < 0.72) {
            nivel = Nivel.NORMAL;
        } else if (sorteio < 0.84) {
            nivel = Nivel.PREFERENCIAL;
        } else if (sorteio < 0.94) {
            nivel = Nivel.ESPECIAL;
        } else {
            nivel = Nivel.DOADOR;
        }
        List<String> embaralhados = new ArrayList<>(codigos);
        Collections.shuffle(embaralhados, ThreadLocalRandom.current());
        int quantos = ThreadLocalRandom.current().nextInt(1, Math.min(2, embaralhados.size()) + 1);
        return new PedidoDeSenha(nivel, embaralhados.subList(0, quantos));
    }

    private static double duracaoAleatoria() {
        return ThreadLocalRandom.current().nextDouble(60, 180);
    }

    private record Etapa(double desde, double duracao) {
    }

    public record EstadoDoSimulador(boolean ativo, int velocidade, int guicheDeQuemTesta) {
    }
}
