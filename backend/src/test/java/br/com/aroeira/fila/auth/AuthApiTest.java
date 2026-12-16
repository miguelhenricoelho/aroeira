package br.com.aroeira.fila.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.aroeira.fila.TesteDeIntegracao;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;

class AuthApiTest extends TesteDeIntegracao {

    static final String ADMIN = "admin@teste.fake";
    static final String SENHA_DO_ADMIN = "senha-do-admin-de-teste";

    @Test
    void areaDaEquipeExigeLogin() throws Exception {
        mvc.perform(get("/api/equipe/painel")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/regra")).andExpect(status().isUnauthorized());
    }

    @Test
    void senhaDaAreaErradaEhRecusada() throws Exception {
        mvc.perform(post("/api/auth/area").with(ipNovo()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidade\": \"aroeira\", \"senha\": \"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Senha da área incorreta."));
    }

    @Test
    void loginSemPassarPelaAreaEhRecusado() throws Exception {
        mvc.perform(post("/api/auth/entrar").with(ipNovo()).contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(ADMIN, SENHA_DO_ADMIN)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void senhaPessoalErradaNaoDizSeOEmailExiste() throws Exception {
        Cookie area = entrarNaArea();
        mvc.perform(post("/api/auth/entrar").with(ipNovo()).cookie(area).contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(ADMIN, "senha-errada-qualquer")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-mail ou senha incorretos."));
        mvc.perform(post("/api/auth/entrar").with(ipNovo()).cookie(area).contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais("ninguem@teste.fake", "senha-errada-qualquer")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-mail ou senha incorretos."));
    }

    @Test
    void fluxoCompletoDasDuasSenhas() throws Exception {
        Sessao sessao = entrar(ADMIN, SENHA_DO_ADMIN);

        mvc.perform(get("/api/equipe/painel").header(HttpHeaders.AUTHORIZATION, "Bearer " + sessao.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guiches.length()").value(3))
                .andExpect(jsonPath("$.modo").value("IMEDIATA"));
    }

    @Test
    void cookiesSaoHttpOnlyEStrict() throws Exception {
        MockHttpServletResponse resposta = mvc.perform(post("/api/auth/area").with(ipNovo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidade\": \"aroeira\", \"senha\": \"area-de-teste\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse();

        String cookie = resposta.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(cookie).contains("HttpOnly", "SameSite=Strict", "Path=/api/auth");
    }

    @Test
    void atendenteNaoEntraNaAdministracao() throws Exception {
        Sessao admin = entrar(ADMIN, SENHA_DO_ADMIN);
        mvc.perform(post("/api/admin/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Socorro", "email": "socorro@teste.fake",
                                 "senha": "senha-da-socorro", "papel": "ATENDENTE"}
                                """))
                .andExpect(status().isCreated());

        Sessao atendente = entrar("socorro@teste.fake", "senha-da-socorro");
        mvc.perform(get("/api/admin/regra").header(HttpHeaders.AUTHORIZATION, "Bearer " + atendente.token()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/equipe/painel").header(HttpHeaders.AUTHORIZATION, "Bearer " + atendente.token()))
                .andExpect(status().isOk());
    }

    @Test
    void renovacaoGiraEDerrubaTudoSeUmTokenUsadoVoltar() throws Exception {
        Sessao sessao = entrar(ADMIN, SENHA_DO_ADMIN);

        MockHttpServletResponse renovada = mvc.perform(post("/api/auth/renovar").cookie(sessao.renovacao()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenDeAcesso").isString())
                .andReturn().getResponse();
        Cookie nova = renovada.getCookie(Cookies.RENOVACAO);
        assertThat(nova).isNotNull();
        assertThat(nova.getValue()).isNotEqualTo(sessao.renovacao().getValue());

        mvc.perform(post("/api/auth/renovar").cookie(sessao.renovacao())).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/renovar").cookie(nova)).andExpect(status().isUnauthorized());
    }

    @Test
    void sairRevogaARenovacao() throws Exception {
        Sessao sessao = entrar(ADMIN, SENHA_DO_ADMIN);
        mvc.perform(post("/api/auth/sair").cookie(sessao.renovacao())).andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/renovar").cookie(sessao.renovacao())).andExpect(status().isUnauthorized());
    }

    @Test
    void adminAlteraARegraDentroDosLimites() throws Exception {
        Sessao admin = entrar(ADMIN, SENHA_DO_ADMIN);
        mvc.perform(put("/api/admin/regra").header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"modo": "GUICHE_PREFERENCIAL", "intercalarACada": 2,
                                 "limiteFilaPreferencial": 1, "minutosPadraoAtendimento": 7}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modo").value("GUICHE_PREFERENCIAL"));
        mvc.perform(put("/api/admin/regra").header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"modo": "IMEDIATA", "intercalarACada": 0,
                                 "limiteFilaPreferencial": 1, "minutosPadraoAtendimento": 7}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ultimoAdministradorNaoPodeSerDesativado() throws Exception {
        Sessao admin = entrar(ADMIN, SENHA_DO_ADMIN);
        Long id = jdbc.sql("select id from usuario where email = :email").param("email", ADMIN)
                .query(Long.class).single();
        mvc.perform(put("/api/admin/usuarios/" + id).header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"papel\": \"ADMIN\", \"ativo\": false}"))
                .andExpect(status().isBadRequest());
    }

    private Cookie entrarNaArea() throws Exception {
        return mvc.perform(post("/api/auth/area").with(ipNovo()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidade\": \"aroeira\", \"senha\": \"area-de-teste\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getCookie(Cookies.AREA);
    }

    Sessao entrar(String email, String senha) throws Exception {
        Cookie area = entrarNaArea();
        MockHttpServletResponse resposta = mvc.perform(post("/api/auth/entrar").with(ipNovo()).cookie(area)
                        .contentType(MediaType.APPLICATION_JSON).content(credenciais(email, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse();
        String token = JsonPath.read(resposta.getContentAsString(), "$.tokenDeAcesso");
        return new Sessao(token, resposta.getCookie(Cookies.RENOVACAO));
    }

    private static String credenciais(String email, String senha) {
        return "{\"email\": \"" + email + "\", \"senha\": \"" + senha + "\"}";
    }

    record Sessao(String token, Cookie renovacao) {
    }
}
