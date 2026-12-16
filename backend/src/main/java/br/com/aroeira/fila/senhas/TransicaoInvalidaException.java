package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.global.ErroDeNegocio;
import org.springframework.http.HttpStatus;

public class TransicaoInvalidaException extends ErroDeNegocio {

    public TransicaoInvalidaException(String detalhe) {
        super(HttpStatus.CONFLICT, "Ação não permitida agora", detalhe);
    }
}
