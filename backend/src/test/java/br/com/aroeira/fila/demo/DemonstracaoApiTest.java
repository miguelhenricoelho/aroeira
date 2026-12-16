package br.com.aroeira.fila.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.aroeira.fila.TesteDeIntegracao;
import br.com.aroeira.fila.filas.Nivel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class DemonstracaoApiTest extends TesteDeIntegracao {

    @Autowired
    private Simulador simulador;

    @AfterEach
    void desligarSimulador() {
        simulador.configurar(false, 1);
    }

    @Test
    void picoDas6hEnchaAFilaDaDemonstracaoSemTocarNaReal() throws Exception {
        emitir("aroeira", Nivel.NORMAL);

        mvc.perform(post("/api/demo/pico").with(ipNovo()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.senhasEmitidas").value(Simulador.SENHAS_NO_PICO));

        long naDemo = contarSenhas("demo");
        assertThat(naDemo).isEqualTo(Simulador.SENHAS_NO_PICO);
        assertThat(contarSenhas("aroeira")).isEqualTo(1);
    }

    @Test
    void guicheDaDemonstracaoFuncionaSemLogin() throws Exception {
        emitir("demo", Nivel.NORMAL);

        mvc.perform(post("/api/demo/guiches/1/chamar").with(ipNovo()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("N001"))
                .andExpect(jsonPath("$.estado").value("CHAMADA"));
        mvc.perform(post("/api/demo/guiches/1/finalizar").with(ipNovo()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADA"));
        mvc.perform(post("/api/demo/guiches/1/voar").with(ipNovo()))
                .andExpect(status().isNotFound());
    }

    @Test
    void reiniciarLimpaSoADemonstracao() throws Exception {
        emitir("demo", Nivel.NORMAL);
        emitir("aroeira", Nivel.NORMAL);

        mvc.perform(post("/api/demo/reiniciar").with(ipNovo())).andExpect(status().isNoContent());

        assertThat(contarSenhas("demo")).isZero();
        assertThat(contarSenhas("aroeira")).isEqualTo(1);
        assertThat(emitir("demo", Nivel.NORMAL).codigo()).isEqualTo("N001");
    }

    @Test
    void simuladorSoAceitaAsVelocidadesPrevistas() throws Exception {
        mvc.perform(post("/api/demo/simulador").with(ipNovo()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ativo\": true, \"velocidade\": 7}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/demo/simulador").with(ipNovo()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ativo\": true, \"velocidade\": 20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.velocidade").value(20));
    }

    @Test
    void simuladorGeraChegadasEOperaOsGuiches() {
        simulador.configurar(true, 20);
        for (int i = 0; i < 8; i++) {
            simulador.passo();
        }

        assertThat(contarSenhas("demo")).isPositive();
        long chamadas = jdbc.sql("""
                        select count(*) from senha s join unidade u on u.id = s.unidade_id
                        where u.slug = 'demo' and s.chamada_em is not null
                        """).query(Long.class).single();
        assertThat(chamadas).isPositive();
    }

    @Test
    void painelDaDemonstracaoEhPublico() throws Exception {
        mvc.perform(get("/api/demo/painel")).andExpect(status().isOk())
                .andExpect(jsonPath("$.guiches.length()").value(3));
    }

    private long contarSenhas(String slug) {
        return jdbc.sql("select count(*) from senha s join unidade u on u.id = s.unidade_id where u.slug = :slug")
                .param("slug", slug).query(Long.class).single();
    }
}
