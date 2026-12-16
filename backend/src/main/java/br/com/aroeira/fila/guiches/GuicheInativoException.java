package br.com.aroeira.fila.guiches;

import br.com.aroeira.fila.global.ErroDeNegocio;
import org.springframework.http.HttpStatus;

public class GuicheInativoException extends ErroDeNegocio {

    public GuicheInativoException(int numero) {
        super(HttpStatus.CONFLICT, "Guichê desativado",
                "O guichê " + numero + " está desativado. Peça para o administrador ativá-lo.");
    }
}
