package br.com.aroeira.fila.guiches;

import br.com.aroeira.fila.global.ErroDeNegocio;
import org.springframework.http.HttpStatus;

public class FilaVaziaException extends ErroDeNegocio {

    public FilaVaziaException() {
        super(HttpStatus.CONFLICT, "Fila vazia", "Não há ninguém aguardando agora.");
    }
}
