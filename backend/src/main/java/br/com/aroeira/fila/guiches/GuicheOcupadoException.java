package br.com.aroeira.fila.guiches;

import br.com.aroeira.fila.global.ErroDeNegocio;
import org.springframework.http.HttpStatus;

public class GuicheOcupadoException extends ErroDeNegocio {

    public GuicheOcupadoException(String codigo) {
        super(HttpStatus.CONFLICT, "Guichê ocupado",
                "Finalize ou marque como ausente a senha " + codigo + " antes de chamar a próxima.");
    }
}
