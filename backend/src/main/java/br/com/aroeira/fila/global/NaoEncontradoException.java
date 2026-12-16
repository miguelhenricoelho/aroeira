package br.com.aroeira.fila.global;

import org.springframework.http.HttpStatus;

public class NaoEncontradoException extends ErroDeNegocio {

    public NaoEncontradoException(String detalhe) {
        super(HttpStatus.NOT_FOUND, "Não encontrado", detalhe);
    }
}
