package br.com.aroeira.fila.senhas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.aroeira.fila.filas.Nivel;
import br.com.aroeira.fila.filas.Serie;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SenhaTest {

    private static final Instant AGORA = Instant.parse("2026-12-15T09:00:00Z");

    private static Senha nova(Nivel nivel) {
        return new Senha(1L, LocalDate.of(2026, 12, 15), nivel, 14, "token", "K7MP", Set.of(1L), AGORA);
    }

    @Test
    void nivelDefineASerieEOCodigo() {
        assertThat(nova(Nivel.NORMAL).getCodigo()).isEqualTo("N014");
        assertThat(nova(Nivel.DOADOR).getSerie()).isEqualTo(Serie.P);
        assertThat(nova(Nivel.DOADOR).getCodigo()).isEqualTo("P014");
    }

    @Test
    void caminhoCompletoGuardaOsHorarios() {
        Senha senha = nova(Nivel.NORMAL);
        senha.chamar(3L, 9L, AGORA.plusSeconds(60));
        senha.iniciarAtendimento(AGORA.plusSeconds(90));
        senha.finalizar(AGORA.plusSeconds(400));

        assertThat(senha.getEstado()).isEqualTo(EstadoSenha.FINALIZADA);
        assertThat(senha.getChamadaEm()).isEqualTo(AGORA.plusSeconds(60));
        assertThat(senha.getAtendimentoEm()).isEqualTo(AGORA.plusSeconds(90));
        assertThat(senha.getFinalizadaEm()).isEqualTo(AGORA.plusSeconds(400));
        assertThat(senha.getGuicheId()).isEqualTo(3L);
    }

    @Test
    void naoChamaDuasVezesAMesmaSenha() {
        Senha senha = nova(Nivel.NORMAL);
        senha.chamar(3L, 9L, AGORA);
        assertThatThrownBy(() -> senha.chamar(2L, 8L, AGORA)).isInstanceOf(SenhaJaChamadaException.class);
    }

    @Test
    void chamarDeNovoTemLimite() {
        Senha senha = nova(Nivel.NORMAL);
        senha.chamar(3L, 9L, AGORA);
        senha.chamarDeNovo();
        senha.chamarDeNovo();
        assertThat(senha.getChamadas()).isEqualTo(Senha.MAXIMO_DE_CHAMADAS);
        assertThatThrownBy(senha::chamarDeNovo).isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void soCancelaQuemAindaNaoFoiChamado() {
        Senha senha = nova(Nivel.NORMAL);
        senha.chamar(3L, 9L, AGORA);
        assertThatThrownBy(() -> senha.cancelar(AGORA)).isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void ausenteSoDepoisDeChamada() {
        Senha senha = nova(Nivel.NORMAL);
        assertThatThrownBy(() -> senha.marcarAusente(AGORA)).isInstanceOf(TransicaoInvalidaException.class);
        senha.chamar(3L, 9L, AGORA);
        senha.marcarAusente(AGORA);
        assertThat(senha.getEstado()).isEqualTo(EstadoSenha.AUSENTE);
    }

    @Test
    void fimDoDiaEncerraOQueFicouAberto() {
        Senha senha = nova(Nivel.NORMAL);
        senha.encerrarNoFimDoDia(AGORA);
        assertThat(senha.getEstado()).isEqualTo(EstadoSenha.CANCELADA);
    }
}
