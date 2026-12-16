package br.com.aroeira.fila.auth;

import br.com.aroeira.fila.filas.Unidade;
import br.com.aroeira.fila.filas.UnidadeRepositorio;
import java.time.Clock;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Primeiro acesso: cria o administrador e a senha da área a partir de variáveis de ambiente,
 * só se ainda não existirem. Nenhuma senha fica no código nem no repositório.
 */
@Component
public class InicializacaoDaEquipe implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InicializacaoDaEquipe.class);
    private static final String UNIDADE = "aroeira";
    private static final String NOME_PADRAO = "Administração";

    private final UnidadeRepositorio unidades;
    private final UsuarioRepositorio usuarios;
    private final PasswordEncoder codificador;
    private final Clock relogio;
    private final String adminNome;
    private final String adminEmail;
    private final String adminSenha;
    private final String senhaDaArea;

    public InicializacaoDaEquipe(UnidadeRepositorio unidades, UsuarioRepositorio usuarios, PasswordEncoder codificador,
                                 Clock relogio,
                                 @Value("${aroeira.inicial.admin-nome:}") String adminNome,
                                 @Value("${aroeira.inicial.admin-email:}") String adminEmail,
                                 @Value("${aroeira.inicial.admin-senha:}") String adminSenha,
                                 @Value("${aroeira.inicial.senha-da-area:}") String senhaDaArea) {
        this.unidades = unidades;
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.relogio = relogio;
        // O nome padrão fica no Java: o .properties não é lido como UTF-8 e estragaria o "ç".
        this.adminNome = adminNome.isBlank() ? NOME_PADRAO : adminNome;
        this.adminEmail = adminEmail;
        this.adminSenha = adminSenha;
        this.senhaDaArea = senhaDaArea;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) {
        Unidade unidade = unidades.findBySlug(UNIDADE).orElse(null);
        if (unidade == null) {
            return;
        }
        if (unidade.getSenhaAreaHash() == null && !senhaDaArea.isBlank()) {
            unidade.definirSenhaArea(codificador.encode(senhaDaArea));
            log.info("Senha da área da equipe definida a partir da variável de ambiente");
        }
        if (!usuarios.existsByUnidadeIdAndPapel(unidade.getId(), Papel.ADMIN)
                && !adminEmail.isBlank() && !adminSenha.isBlank()) {
            usuarios.save(new Usuario(unidade.getId(), adminNome, adminEmail.trim().toLowerCase(Locale.ROOT),
                    codificador.encode(adminSenha), Papel.ADMIN, relogio.instant()));
            log.info("Administrador inicial criado");
        }
    }
}
