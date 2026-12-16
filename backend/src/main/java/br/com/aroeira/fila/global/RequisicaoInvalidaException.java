package br.com.aroeira.fila.global;

import org.springframework.http.HttpStatus;

public class RequisicaoInvalidaException extends ErroDeNegocio {

    public RequisicaoInvalidaException(String detalhe) {
        super(HttpStatus.BAD_REQUEST, "Pedido inválido", detalhe);
    }
}
