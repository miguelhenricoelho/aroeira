package br.com.aroeira.fila.auth;

import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.global.AcessoNegadoException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.SecretKey;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

/**
 * Emite o token de acesso (15 minutos, só na memória do navegador) e o passe da área da equipe
 * (12 horas, cookie HttpOnly), que é a primeira das duas senhas.
 */
@Component
public class EmissorDeTokens {

    static final Duration VALIDADE_DO_ACESSO = Duration.ofMinutes(15);
    static final Duration VALIDADE_DA_AREA = Duration.ofHours(12);
    static final String CLAIM_UNIDADE = "unidade";
    static final String CLAIM_PAPEL = "papel";
    static final String CLAIM_NOME = "nome";

    private final JwtEncoder codificador;
    private final JwtDecoder decodificadorDaArea;
    private final Clock relogio;

    public EmissorDeTokens(JwtEncoder codificador, SecretKey chaveDosTokens, Clock relogio) {
        this.codificador = codificador;
        this.decodificadorDaArea = ConfiguracaoJwt.decodificadorDoTipo(chaveDosTokens, ConfiguracaoJwt.TIPO_AREA);
        this.relogio = relogio;
    }

    public TokenDeAcesso acesso(Usuario usuario) {
        Instant agora = relogio.instant();
        Instant expiraEm = agora.plus(VALIDADE_DO_ACESSO);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ConfiguracaoJwt.EMISSOR)
                .subject(String.valueOf(usuario.getId()))
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .claim(ConfiguracaoJwt.CLAIM_TIPO, ConfiguracaoJwt.TIPO_ACESSO)
                .claim(CLAIM_UNIDADE, usuario.getUnidadeId())
                .claim(CLAIM_PAPEL, usuario.getPapel().name())
                .claim(CLAIM_NOME, usuario.getNome())
                .build();
        return new TokenDeAcesso(codificar(claims), expiraEm);
    }

    public String area(Unidade unidade) {
        Instant agora = relogio.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ConfiguracaoJwt.EMISSOR)
                .subject(unidade.getSlug())
                .issuedAt(agora)
                .expiresAt(agora.plus(VALIDADE_DA_AREA))
                .claim(ConfiguracaoJwt.CLAIM_TIPO, ConfiguracaoJwt.TIPO_AREA)
                .claim(CLAIM_UNIDADE, unidade.getId())
                .build();
        return codificar(claims);
    }

    /** Devolve a unidade liberada pelo passe da área, ou recusa se ele não vale mais. */
    public Long unidadeDaArea(String passe) {
        Jwt jwt;
        try {
            jwt = decodificadorDaArea.decode(passe);
        } catch (JwtException e) {
            throw areaVencida();
        }
        if (jwt.getClaims().get(CLAIM_UNIDADE) instanceof Number unidade) {
            return unidade.longValue();
        }
        throw areaVencida();
    }

    private static AcessoNegadoException areaVencida() {
        return new AcessoNegadoException("A senha da área venceu. Digite de novo.");
    }

    private String codificar(JwtClaimsSet claims) {
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificador.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
    }

    public record TokenDeAcesso(String valor, Instant expiraEm) {
    }
}
