package br.com.aroeira.fila.global;

import jakarta.servlet.http.HttpServletRequest;

public final class Requisicoes {

    private Requisicoes() {
    }

    /** IP de quem fez o pedido. Atrás do proxy do Render, vem do X-Forwarded-For (forward-headers-strategy). */
    public static String ip(HttpServletRequest requisicao) {
        return requisicao.getRemoteAddr();
    }
}
