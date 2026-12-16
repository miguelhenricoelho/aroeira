package br.com.aroeira.fila.global;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Em produção, o front em React vai dentro do .jar (pasta static) e o mesmo serviço entrega o site e a API.
 * Endereços do site sem arquivo (como /s/{token} ou /equipe) devolvem o index.html, e o React Router decide a tela.
 * Nada que comece com /api ou /ws cai nessa regra.
 */
@Configuration
public class ConfiguracaoDoSite implements WebMvcConfigurer {

    private static final Resource INDEX = new ClassPathResource("static/index.html");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registro) {
        registro.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new ResolvedorDoSite());
    }

    static final class ResolvedorDoSite extends PathResourceResolver {

        @Override
        protected Resource getResource(String caminho, Resource local) throws IOException {
            if (caminho.startsWith("api/") || caminho.equals("api") || caminho.startsWith("ws")) {
                return null;
            }
            if (!caminho.isEmpty()) {
                Resource arquivo = local.createRelative(caminho);
                if (arquivo.exists() && arquivo.isReadable()) {
                    return arquivo;
                }
                if (caminho.contains(".")) {
                    return null;
                }
            }
            return INDEX.exists() ? INDEX : null;
        }
    }
}
