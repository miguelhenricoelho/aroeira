package br.com.aroeira.fila.horario;

import br.com.aroeira.fila.global.ErroDeNegocio;
import org.springframework.http.HttpStatus;

public class ForaDoHorarioException extends ErroDeNegocio {

    public ForaDoHorarioException() {
        super(HttpStatus.CONFLICT, "Clínica fechada",
                "A clínica está fechada agora. As senhas voltam a ser emitidas quando ela abrir.");
    }
}
