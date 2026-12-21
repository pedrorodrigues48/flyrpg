package br.com.flyrpg.comum;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * A documentação da API, em /swagger-ui.html. O springdoc lê os controllers
 * sozinho; aqui só entram o título e o botão "Authorize" pra colar o token.
 */
@Configuration
public class ConfiguracaoDoSwagger {

    private static final String TOKEN = "token";

    static {
        // O UsuarioLogado vem do token, não da requisição: não aparece como campo no Swagger
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(UsuarioLogado.class);
    }

    @Bean
    OpenAPI documentacaoDaApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("FlyRPG API")
                        .version("0.1.0")
                        .description("Tudo o que o jogador e o mestre de D&D 5e precisam. "
                                + "Faça login em /api/contas/login e cole o token em Authorize.")
                        .license(new License().name("MIT").url("https://opensource.org/license/mit")))
                .components(new Components().addSecuritySchemes(TOKEN, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(TOKEN));
    }
}
