package br.com.aroeira.fila.global;

import org.springframework.http.HttpStatus;

public class MuitasTentativasException extends ErroDeNegocio {

    public MuitasTentativasException() {
        super(HttpStatus.TOO_MANY_REQUESTS, "Muitas tentativas",
                "Foram muitas tentativas em pouco tempo. Espere um minuto e tente de novo.");
    }
}
