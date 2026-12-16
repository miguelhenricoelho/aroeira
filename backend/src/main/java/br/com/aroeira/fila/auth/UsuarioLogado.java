package br.com.aroeira.fila.auth;

import org.springframework.security.oauth2.jwt.Jwt;

/** Quem está usando a área da equipe, lido do token de acesso já validado. */
public record UsuarioLogado(Long id, Long unidadeId, Papel papel) {

    public static UsuarioLogado de(Jwt jwt) {
        Long unidadeId = ((Number) jwt.getClaims().get(EmissorDeTokens.CLAIM_UNIDADE)).longValue();
        Papel papel = Papel.valueOf(jwt.getClaimAsString(EmissorDeTokens.CLAIM_PAPEL));
        return new UsuarioLogado(Long.valueOf(jwt.getSubject()), unidadeId, papel);
    }
}
