package br.com.aroeira.fila.demo;

import br.com.aroeira.fila.filas.UnidadeRepositorio;
import br.com.aroeira.fila.global.LimiteDeTentativas;
import br.com.aroeira.fila.global.Requisicoes;
import br.com.aroeira.fila.guiches.GuicheServico;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.PainelDaEquipe;
import br.com.aroeira.fila.guiches.VisoesDoGuiche.SenhaNoGuiche;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas do modo demonstração, sem login. Só agem sobre a unidade "demo", que é separada da real.
 * Totem, TV e acompanhamento da demonstração usam as rotas públicas com a unidade "demo".
 */
@RestController
@RequestMapping("/api/demo")
public class DemoControlador {

    private static final Duration UM_MINUTO = Duration.ofMinutes(1);
    private static final int ACOES_POR_MINUTO = 120;
    private static final int PICOS_POR_MINUTO = 3;

    private final Simulador simulador;
    private final GuicheServico guiches;
    private final UnidadeRepositorio unidades;
    private final LimiteDeTentativas limite;

    public DemoControlador(Simulador simulador, GuicheServico guiches, UnidadeRepositorio unidades,
                           LimiteDeTentativas limite) {
        this.simulador = simulador;
        this.guiches = guiches;
        this.unidades = unidades;
        this.limite = limite;
    }

    @GetMapping("/painel")
    public PainelDaEquipe painel() {
        return guiches.painel(unidadeDemo());
    }

    @PostMapping("/guiches/{numero}/{acao}")
    public SenhaNoGuiche agir(@PathVariable int numero, @PathVariable String acao, HttpServletRequest requisicao) {
        limite.registrar("demo:" + Requisicoes.ip(requisicao), ACOES_POR_MINUTO, UM_MINUTO);
        Long unidadeId = unidadeDemo();
        Long guicheId = guiches.guichePorNumero(unidadeId, numero).getId();
        return switch (AcaoDoGuiche.doCaminho(acao)) {
            case CHAMAR -> guiches.chamarProxima(unidadeId, guicheId, null);
            case CHAMAR_DE_NOVO -> guiches.chamarDeNovo(unidadeId, guicheId, null);
            case INICIAR -> guiches.iniciarAtendimento(unidadeId, guicheId, null);
            case FINALIZAR -> guiches.finalizar(unidadeId, guicheId, null);
            case AUSENTE -> guiches.marcarAusente(unidadeId, guicheId, null);
        };
    }

    @GetMapping("/simulador")
    public Simulador.EstadoDoSimulador simulador() {
        return simulador.estado();
    }

    @PostMapping("/simulador")
    public Simulador.EstadoDoSimulador configurar(@RequestBody PedidoDoSimulador pedido,
                                                  HttpServletRequest requisicao) {
        limite.registrar("demo:" + Requisicoes.ip(requisicao), ACOES_POR_MINUTO, UM_MINUTO);
        return simulador.configurar(pedido.ativo(), pedido.velocidade());
    }

    @PostMapping("/pico")
    public PicoSimulado pico(HttpServletRequest requisicao) {
        limite.registrar("demo-pico:" + Requisicoes.ip(requisicao), PICOS_POR_MINUTO, UM_MINUTO);
        return new PicoSimulado(simulador.simularPico());
    }

    @PostMapping("/reiniciar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reiniciar(HttpServletRequest requisicao) {
        limite.registrar("demo-pico:" + Requisicoes.ip(requisicao), PICOS_POR_MINUTO, UM_MINUTO);
        simulador.reiniciar();
    }

    private Long unidadeDemo() {
        return unidades.buscarPorSlug(Simulador.UNIDADE).getId();
    }

    public record PedidoDoSimulador(boolean ativo, int velocidade) {
    }

    public record PicoSimulado(int senhasEmitidas) {
    }
}
