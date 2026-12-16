package br.com.aroeira.fila.global;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Toda resposta de erro sai em Problem Details (RFC 9457), com texto em português e sem detalhe interno. */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(ErroDeNegocio.class)
    public ProblemDetail erroDeNegocio(ErroDeNegocio erro) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(erro.status(), erro.getMessage());
        problema.setTitle(erro.titulo());
        problema.setProperty("codigo", erro.getClass().getSimpleName());
        return problema;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception erro) {
        log.error("Erro inesperado", erro);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Algo deu errado do nosso lado. Tente de novo em instantes.");
        problema.setTitle("Erro interno");
        return problema;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException erro,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<String> campos = erro.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
                .toList();
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Alguns campos não estão certos.");
        problema.setTitle("Pedido inválido");
        problema.setProperty("campos", campos);
        return ResponseEntity.badRequest().body(problema);
    }
}
