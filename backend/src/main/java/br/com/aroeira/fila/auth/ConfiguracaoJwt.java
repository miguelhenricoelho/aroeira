package br.com.aroeira.fila.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * JWT assinado com HS256. O segredo vem só da variável de ambiente AROEIRA_JWT_SEGREDO
 * e precisa de pelo menos 32 bytes.
 */
@Configuration
public class ConfiguracaoJwt {

    static final String EMISSOR = "aroeira";
    static final String CLAIM_TIPO = "tipo";
    static final String TIPO_ACESSO = "acesso";
    static final String TIPO_AREA = "area";
    private static final int TAMANHO_MINIMO_DO_SEGREDO = 32;

    @Bean
    public SecretKey chaveDosTokens(@Value("${aroeira.jwt.segredo}") String segredo) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < TAMANHO_MINIMO_DO_SEGREDO) {
            throw new IllegalStateException("AROEIRA_JWT_SEGREDO precisa ter pelo menos 32 caracteres");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder codificadorDeTokens(SecretKey chaveDosTokens) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chaveDosTokens));
    }

    /** Decodificador usado pelo resource server: só aceita tokens de acesso. */
    @Bean
    public JwtDecoder decodificadorDeTokens(SecretKey chaveDosTokens) {
        return decodificadorDoTipo(chaveDosTokens, TIPO_ACESSO);
    }

    static NimbusJwtDecoder decodificadorDoTipo(SecretKey chave, String tipo) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder.withSecretKey(chave)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decodificador.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(EMISSOR),
                new JwtClaimValidator<String>(CLAIM_TIPO, tipo::equals)));
        return decodificador;
    }
}
