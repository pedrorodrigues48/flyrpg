package br.com.flyrpg.comum.seguranca;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class ConfiguracaoWeb implements WebMvcConfigurer {

    private final ResolvedorDeUsuarioLogado resolvedor;

    ConfiguracaoWeb(ResolvedorDeUsuarioLogado resolvedor) {
        this.resolvedor = resolvedor;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvedores) {
        resolvedores.add(resolvedor);
    }
}
