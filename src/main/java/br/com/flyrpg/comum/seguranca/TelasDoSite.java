package br.com.flyrpg.comum.seguranca;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Na publicação, a API também entrega as telas: o Dockerfile põe o site compilado em "static".
 * No PC essa pasta não existe e quem entrega as telas é o Vite.
 */
@Configuration
class TelasDoSite implements WebMvcConfigurer {

    private static final String PASTA = "classpath:/static/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registro) {
        // O nome destes arquivos muda quando o conteúdo muda: o navegador pode guardar sem perguntar de novo
        registro.addResourceHandler("/assets/**")
                .addResourceLocations(PASTA + "assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());
        // O index.html e o sw.js têm sempre o mesmo nome: o navegador pergunta toda vez se mudaram
        registro.addResourceHandler("/**")
                .addResourceLocations(PASTA)
                .setCacheControl(CacheControl.noCache())
                .resourceChain(false)
                .addResolver(new ArquivoOuTela());
    }

    /** Quem escolhe a tela é o React: /op/personagens/3 não é um arquivo, então a resposta é o index.html. */
    private static class ArquivoOuTela extends PathResourceResolver {

        private static final Set<String> DA_API = Set.of("api", "ws", "v3", "swagger-ui");

        @Override
        protected Resource getResource(String caminho, Resource pasta) throws IOException {
            Resource arquivo = super.getResource(caminho, pasta);
            if (arquivo != null || DA_API.contains(caminho.split("/", 2)[0])
                    || StringUtils.getFilenameExtension(caminho) != null) {
                return arquivo;
            }
            return super.getResource("index.html", pasta);
        }
    }
}
