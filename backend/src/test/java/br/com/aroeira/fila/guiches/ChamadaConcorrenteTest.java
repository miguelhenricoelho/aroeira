package br.com.aroeira.fila.guiches;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.aroeira.fila.TesteDeIntegracao;
import br.com.aroeira.fila.filas.Nivel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Teste obrigatório do adendo (J.6): vários guichês chamando ao mesmo tempo nunca recebem a mesma
 * senha, e nenhuma senha fica para trás.
 */
class ChamadaConcorrenteTest extends TesteDeIntegracao {

    private static final int GUICHES = 10;
    private static final int SENHAS = 80;

    @Autowired
    private GuicheServico guiches;

    @Test
    void guichesChamandoJuntosNuncaRepetemSenha() throws Exception {
        Long unidadeId = unidade("aroeira");
        List<Long> idsDosGuiches = criarGuiches(unidadeId);
        for (int i = 0; i < SENHAS; i++) {
            emitir("aroeira", i % 5 == 0 ? Nivel.PREFERENCIAL : Nivel.NORMAL);
        }

        Collection<String> chamadas = new ConcurrentLinkedQueue<>();
        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(GUICHES);
        List<Future<?>> trabalhos = new ArrayList<>();
        for (Long guicheId : idsDosGuiches) {
            trabalhos.add(executor.submit(() -> {
                largada.await();
                while (true) {
                    try {
                        chamadas.add(guiches.chamarProxima(unidadeId, guicheId, null).codigo());
                        guiches.finalizar(unidadeId, guicheId, null);
                    } catch (FilaVaziaException acabou) {
                        return null;
                    }
                }
            }));
        }
        largada.countDown();
        for (Future<?> trabalho : trabalhos) {
            trabalho.get(60, TimeUnit.SECONDS);
        }
        executor.shutdown();

        assertThat(chamadas).hasSize(SENHAS);
        assertThat(new HashSet<>(chamadas)).hasSize(SENHAS);
        long finalizadas = jdbc.sql("select count(*) from senha where estado = 'FINALIZADA'").query(Long.class).single();
        assertThat(finalizadas).isEqualTo(SENHAS);
    }

    @Test
    void cliquesSimultaneosRecebemSenhasDiferentes() throws Exception {
        Long unidadeId = unidade("aroeira");
        List<Long> idsDosGuiches = criarGuiches(unidadeId);
        for (int i = 0; i < GUICHES; i++) {
            emitir("aroeira", Nivel.NORMAL);
        }

        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(GUICHES);
        List<Future<String>> chamadas = new ArrayList<>();
        for (Long guicheId : idsDosGuiches) {
            chamadas.add(executor.submit(() -> {
                largada.await();
                return guiches.chamarProxima(unidadeId, guicheId, null).codigo();
            }));
        }
        largada.countDown();
        List<String> codigos = new ArrayList<>();
        for (Future<String> chamada : chamadas) {
            codigos.add(chamada.get(30, TimeUnit.SECONDS));
        }
        executor.shutdown();

        assertThat(new HashSet<>(codigos)).hasSize(GUICHES);
    }

    private List<Long> criarGuiches(Long unidadeId) {
        for (int numero = 4; numero <= GUICHES; numero++) {
            jdbc.sql("insert into guiche (unidade_id, numero, preferencial) values (:unidade, :numero, false)")
                    .param("unidade", unidadeId).param("numero", numero).update();
        }
        return jdbc.sql("select id from guiche where unidade_id = :unidade order by numero")
                .param("unidade", unidadeId).query(Long.class).list();
    }
}
