package br.com.aroeira.fila.guiches;

import br.com.aroeira.fila.global.ErroDeNegocio;
import org.springframework.http.HttpStatus;

public class GuicheLivreException extends ErroDeNegocio {

    public GuicheLivreException() {
        super(HttpStatus.CONFLICT, "Guichê sem senha", "Este guichê não está com nenhuma senha agora.");
    }
}
