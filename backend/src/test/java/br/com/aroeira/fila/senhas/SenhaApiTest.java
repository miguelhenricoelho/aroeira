package br.com.aroeira.fila.senhas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.aroeira.fila.TesteDeIntegracao;
import br.com.aroeira.fila.filas.Nivel;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class SenhaApiTest extends TesteDeIntegracao {

    private static final String PEDIDO_NORMAL = """
            {"nivel": "NORMAL", "servicos": ["coleta", "ultrassom"]}
            """;

    @Test
    void totemEmiteSenhaSemNenhumDadoPessoal() throws Exception {
        String corpo = mvc.perform(post("/api/publico/aroeira/senhas").with(ipNovo())
                        .contentType(MediaType.APPLICATION_JSON).content(PEDIDO_NORMAL))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("N001"))
                .andExpect(jsonPath("$.estado").value("EMITIDA"))
                .andExpect(jsonPath("$.pessoasAFrente").value(0))
                .andExpect(jsonPath("$.servicos[0]").value("Coleta de sangue"))
                .andExpect(jsonPath("$.servicos[1]").value("Ultrassom"))
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(corpo, "$.token");
        assertThat(token).hasSize(22);
        assertThat(corpo).doesNotContain("nome", "cpf", "documento");
    }

    @Test
    void acompanhamentoMostraQuantasPessoasEstaoAFrente() throws Exception {
        emitir("aroeira", Nivel.NORMAL);
        emitir("aroeira", Nivel.NORMAL);
        SenhaPublica terceira = emitir("aroeira", Nivel.NORMAL);
        emitir("aroeira", Nivel.PREFERENCIAL);

        // A senha P emitida depois passa à frente: a posição pode subir, e a página explica isso.
        mvc.perform(get("/api/publico/senhas/" + terceira.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("N003"))
                .andExpect(jsonPath("$.pessoasAFrente").value(3))
                .andExpect(jsonPath("$.estimativa.minimo").isNumber())
                .andExpect(jsonPath("$.estimativa.maximo").isNumber());
    }

    @Test
    void codigoCurtoDoPapelLevaAoToken() throws Exception {
        SenhaPublica senha = emitir("aroeira", Nivel.NORMAL);
        String digitado = senha.codigoCurto().toLowerCase().substring(0, 2) + "-" + senha.codigoCurto().substring(2);

        mvc.perform(get("/api/publico/aroeira/senhas/codigo/" + digitado).with(ipNovo()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(senha.token()));
    }

    @Test
    void codigoCurtoErradoDevolveProblemaEmPortugues() throws Exception {
        mvc.perform(get("/api/publico/aroeira/senhas/codigo/AAAA").with(ipNovo()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Não encontrado"));
    }

    @Test
    void pessoaPodeCancelarAPropriaSenha() throws Exception {
        SenhaPublica senha = emitir("aroeira", Nivel.NORMAL);

        mvc.perform(post("/api/publico/senhas/" + senha.token() + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
        mvc.perform(post("/api/publico/senhas/" + senha.token() + "/cancelar"))
                .andExpect(status().isConflict());
    }

    @Test
    void pedidoInvalidoListaOsCampos() throws Exception {
        mvc.perform(post("/api/publico/aroeira/senhas").with(ipNovo())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"servicos\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Pedido inválido"))
                .andExpect(jsonPath("$.campos", hasItem("nivel: escolha o tipo de atendimento")));
    }

    @Test
    void exameDesconhecidoEhRecusado() throws Exception {
        mvc.perform(post("/api/publico/aroeira/senhas").with(ipNovo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nivel\": \"NORMAL\", \"servicos\": [\"tomografia\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unidadeQueNaoExisteDa404() throws Exception {
        mvc.perform(post("/api/publico/nao-existe/senhas").with(ipNovo())
                        .contentType(MediaType.APPLICATION_JSON).content(PEDIDO_NORMAL))
                .andExpect(status().isNotFound());
    }

    @Test
    void listaOsExamesDaUnidade() throws Exception {
        mvc.perform(get("/api/publico/aroeira/servicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].codigo").value("coleta"));
    }

    @Test
    void numeracaoEhSeparadaPorSerie() {
        assertThat(emitir("aroeira", Nivel.NORMAL).codigo()).isEqualTo("N001");
        assertThat(emitir("aroeira", Nivel.DOADOR).codigo()).isEqualTo("P001");
        assertThat(emitir("aroeira", Nivel.NORMAL).codigo()).isEqualTo("N002");
    }
}
