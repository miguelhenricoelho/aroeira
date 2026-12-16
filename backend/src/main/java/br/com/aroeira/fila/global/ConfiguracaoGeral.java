package br.com.aroeira.fila.global;

import br.com.aroeira.fila.senhas.GeradorDeCodigos;
import java.security.SecureRandom;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ConfiguracaoGeral {

    @Bean
    public Clock relogio() {
        return Clock.system(FusoHorario.ZONA);
    }

    @Bean
    public SecureRandom aleatorioSeguro() {
        return new SecureRandom();
    }

    @Bean
    public GeradorDeCodigos geradorDeCodigos(SecureRandom aleatorioSeguro) {
        return new GeradorDeCodigos(aleatorioSeguro);
    }

    @Bean
    public PasswordEncoder codificadorDeSenha() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
