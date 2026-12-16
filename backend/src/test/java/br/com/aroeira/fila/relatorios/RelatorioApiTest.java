package br.com.aroeira.fila.relatorios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.aroeira.fila.TesteDeIntegracao;
import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.global.FusoHorario;
import br.com.aroeira.fila.guiches.GuicheServico;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class RelatorioApiTest extends TesteDeIntegracao {

    @Autowired
    private GuicheServico guiches;

    @Test
    void relatorioContaAsSenhasDoPeriodo() throws Exception {
        emitir("aroeira", Nivel.NORMAL);
        emitir("aroeira", Nivel.PREFERENCIAL);
        Long unidadeId = unidade("aroeira");
        Long guicheId = guiche("aroeira", 2);
        guiches.chamarProxima(unidadeId, guicheId, null);
        guiches.iniciarAtendimento(unidadeId, guicheId, null);
        guiches.finalizar(unidadeId, guicheId, null);
        String hoje = LocalDate.now(FusoHorario.ZONA).toString();

        mvc.perform(get("/api/admin/relatorios").param("de", hoje).param("ate", hoje)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDoAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emitidas").value(2))
                .andExpect(jsonPath("$.finalizadas").value(1))
                .andExpect(jsonPath("$.porNivel.length()").value(2));
    }

    @Test
    void csvSaiComUmaLinhaPorSenha() throws Exception {
        emitir("aroeira", Nivel.NORMAL);
        String hoje = LocalDate.now(FusoHorario.ZONA).toString();

        String csv = mvc.perform(get("/api/admin/relatorios/csv").param("de", hoje).param("ate", hoje)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDoAdmin()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(csv.lines()).hasSize(2);
        assertThat(csv).contains("data;senha;tipo;exames").contains(";N001;Normal;Coleta de sangue;EMITIDA;");
    }

    @Test
    void periodoMuitoLongoEhRecusado() throws Exception {
        mvc.perform(get("/api/admin/relatorios").param("de", "2026-01-01").param("ate", "2026-12-31")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDoAdmin()))
                .andExpect(status().isBadRequest());
    }

    private String tokenDoAdmin() throws Exception {
        Cookie area = mvc.perform(post("/api/auth/area").with(ipNovo()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidade\": \"aroeira\", \"senha\": \"area-de-teste\"}"))
                .andReturn().getResponse().getCookie("aroeira_area");
        String corpo = mvc.perform(post("/api/auth/entrar").with(ipNovo()).cookie(area)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"admin@teste.fake\", \"senha\": \"senha-do-admin-de-teste\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.tokenDeAcesso");
    }
}
