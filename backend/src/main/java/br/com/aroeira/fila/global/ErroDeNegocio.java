package br.com.aroeira.fila.global;

import org.springframework.http.HttpStatus;

/** Base dos erros esperados. O tratador transforma cada um em Problem Details (RFC 9457) em português. */
public abstract class ErroDeNegocio extends RuntimeException {

    private final HttpStatus status;
    private final String titulo;

    protected ErroDeNegocio(HttpStatus status, String titulo, String detalhe) {
        super(detalhe);
        this.status = status;
        this.titulo = titulo;
    }

    public HttpStatus status() {
        return status;
    }

    public String titulo() {
        return titulo;
    }
}
