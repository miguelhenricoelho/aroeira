package br.com.aroeira.fila.relatorios;

import br.com.aroeira.fila.auth.UsuarioLogado;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/relatorios")
public class RelatorioControlador {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final RelatorioServico servico;

    public RelatorioControlador(RelatorioServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public Relatorio gerar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
                           @AuthenticationPrincipal Jwt jwt) {
        return servico.gerar(UsuarioLogado.de(jwt).unidadeId(), de, ate);
    }

    @GetMapping("/csv")
    public ResponseEntity<String> csv(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
                                      @AuthenticationPrincipal Jwt jwt) {
        String nome = "aroeira-senhas-" + de + "-a-" + ate + ".csv";
        return ResponseEntity.ok()
                .contentType(CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nome).build().toString())
                .body(servico.csv(UsuarioLogado.de(jwt).unidadeId(), de, ate));
    }
}
