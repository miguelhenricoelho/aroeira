package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.global.ErroDeNegocio;
import org.springframework.http.HttpStatus;

public class SenhaJaChamadaException extends ErroDeNegocio {

    public SenhaJaChamadaException(String codigo) {
        super(HttpStatus.CONFLICT, "Senha já chamada", "A senha " + codigo + " já foi chamada.");
    }
}
