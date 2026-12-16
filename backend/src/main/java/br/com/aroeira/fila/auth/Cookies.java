package br.com.aroeira.fila.auth;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** Cookies HttpOnly, SameSite=Strict e restritos a /api/auth: o JavaScript da página nunca os lê. */
@Component
public class Cookies {

    public static final String AREA = "aroeira_area";
    public static final String RENOVACAO = "aroeira_renovacao";
    private static final String CAMINHO = "/api/auth";

    private final boolean seguros;

    public Cookies(@Value("${aroeira.cookies.seguros:true}") boolean seguros) {
        this.seguros = seguros;
    }

    public ResponseCookie area(String valor) {
        return criar(AREA, valor, EmissorDeTokens.VALIDADE_DA_AREA);
    }

    public ResponseCookie renovacao(String valor) {
        return criar(RENOVACAO, valor, AuthServico.VALIDADE_DA_RENOVACAO);
    }

    public ResponseCookie apagar(String nome) {
        return criar(nome, "", Duration.ZERO);
    }

    private ResponseCookie criar(String nome, String valor, Duration validade) {
        return ResponseCookie.from(nome, valor)
                .httpOnly(true)
                .secure(seguros)
                .sameSite("Strict")
                .path(CAMINHO)
                .maxAge(validade)
                .build();
    }
}
