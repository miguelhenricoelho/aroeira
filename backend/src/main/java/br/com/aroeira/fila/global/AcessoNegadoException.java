package br.com.aroeira.fila.global;

import org.springframework.http.HttpStatus;

public class AcessoNegadoException extends ErroDeNegocio {

    public AcessoNegadoException(String detalhe) {
        super(HttpStatus.UNAUTHORIZED, "Acesso negado", detalhe);
    }
}
