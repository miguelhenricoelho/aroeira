package br.com.aroeira.fila.painel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.aroeira.fila.TesteDeIntegracao;
import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.guiches.GuicheServico;
import br.com.aroeira.fila.senhas.SenhaPublica;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.converter.MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

/** O painel da TV e o celular recebem a chamada pelo WebSocket, sem precisar recarregar. */
class TempoRealTest extends TesteDeIntegracao {

    private static final long ESPERA_DA_ASSINATURA_MS = 500;

    @Value("${local.server.port}")
    private int porta;

    @Autowired
    private GuicheServico guiches;

    private WebSocketStompClient cliente;
    private StompSession sessao;

    @AfterEach
    void desconectar() {
        if (sessao != null && sessao.isConnected()) {
            sessao.disconnect();
        }
        if (cliente != null) {
            cliente.stop();
        }
    }

    @Test
    void painelDaTvRecebeAChamada() throws Exception {
        BlockingQueue<String> recebidas = assinar("/topic/unidades/aroeira/chamadas");
        emitir("aroeira", Nivel.NORMAL);

        guiches.chamarProxima(unidade("aroeira"), guiche("aroeira", 2), null);

        String mensagem = recebidas.poll(5, TimeUnit.SECONDS);
        assertThat(mensagem).isNotNull().contains("\"codigo\":\"N001\"").contains("\"guiche\":2");
    }

    @Test
    void celularRecebeAMudancaDaPropriaSenha() throws Exception {
        SenhaPublica senha = emitir("aroeira", Nivel.NORMAL);
        BlockingQueue<String> recebidas = assinar("/topic/senhas/" + senha.token());

        guiches.chamarProxima(unidade("aroeira"), guiche("aroeira", 3), null);

        String mensagem = recebidas.poll(5, TimeUnit.SECONDS);
        assertThat(mensagem).isNotNull().contains("\"estado\":\"CHAMADA\"").contains("\"guiche\":3");
    }

    @Test
    void painelPublicoListaAsUltimasChamadas() throws Exception {
        emitir("aroeira", Nivel.NORMAL);
        guiches.chamarProxima(unidade("aroeira"), guiche("aroeira", 1), null);

        mvc.perform(get("/api/publico/aroeira/painel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ultimas[0].codigo").value("N001"))
                .andExpect(jsonPath("$.ultimas[0].guiche").value(1));
        mvc.perform(get("/api/publico/aroeira/situacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ABERTO"));
    }

    private BlockingQueue<String> assinar(String topico) throws Exception {
        cliente = new WebSocketStompClient(new StandardWebSocketClient());
        cliente.setMessageConverter(new ConversorDeTexto());
        sessao = cliente.connectAsync("ws://localhost:" + porta + "/ws", new StompSessionHandlerAdapter() {
        }).get(5, TimeUnit.SECONDS);

        BlockingQueue<String> recebidas = new LinkedBlockingQueue<>();
        sessao.subscribe(topico, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders cabecalhos) {
                return String.class;
            }

            @Override
            public void handleFrame(StompHeaders cabecalhos, Object corpo) {
                recebidas.add((String) corpo);
            }
        });
        Thread.sleep(ESPERA_DA_ASSINATURA_MS);
        return recebidas;
    }

    /** Lê o corpo do quadro como texto, seja qual for o content-type. */
    static final class ConversorDeTexto implements MessageConverter {

        @Override
        public Object fromMessage(Message<?> mensagem, Class<?> tipo) {
            Object corpo = mensagem.getPayload();
            return corpo instanceof byte[] bytes ? new String(bytes, StandardCharsets.UTF_8) : String.valueOf(corpo);
        }

        @Override
        public Message<?> toMessage(Object corpo, MessageHeaders cabecalhos) {
            return MessageBuilder.createMessage(String.valueOf(corpo).getBytes(StandardCharsets.UTF_8), cabecalhos);
        }
    }
}
