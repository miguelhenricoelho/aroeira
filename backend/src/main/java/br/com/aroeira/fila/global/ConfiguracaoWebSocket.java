package br.com.aroeira.fila.global;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * STOMP em /ws. Quem se conecta só pode assinar tópicos: nenhum navegador consegue publicar
 * uma chamada falsa no painel da TV.
 */
@Configuration
@EnableWebSocketMessageBroker
public class ConfiguracaoWebSocket implements WebSocketMessageBrokerConfigurer {

    private final List<String> origens;

    public ConfiguracaoWebSocket(@Value("${aroeira.origens}") List<String> origens) {
        this.origens = origens;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registro) {
        registro.addEndpoint("/ws").setAllowedOriginPatterns(origens.toArray(String[]::new));
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registro) {
        registro.enableSimpleBroker("/topic");
        registro.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registro) {
        registro.interceptors(new SoAssinarTopicos());
    }

    static final class SoAssinarTopicos implements ChannelInterceptor {

        @Override
        public Message<?> preSend(Message<?> mensagem, MessageChannel canal) {
            StompHeaderAccessor cabecalhos = MessageHeaderAccessor.getAccessor(mensagem, StompHeaderAccessor.class);
            if (cabecalhos == null || cabecalhos.getCommand() == null) {
                return mensagem;
            }
            StompCommand comando = cabecalhos.getCommand();
            if (comando == StompCommand.SEND) {
                throw new MessagingException("Este canal só aceita assinaturas.");
            }
            if (comando == StompCommand.SUBSCRIBE) {
                String destino = cabecalhos.getDestination();
                if (destino == null || !destino.startsWith("/topic/")) {
                    throw new MessagingException("Tópico não permitido.");
                }
            }
            return mensagem;
        }
    }
}
