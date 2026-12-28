package br.com.flyrpg.comum.seguranca;

import static java.nio.charset.StandardCharsets.UTF_8;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ContentSecurityPolicyHeaderWriter;
import org.springframework.security.web.header.writers.DelegatingRequestMatcherHeaderWriter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;

/**
 * Quem pode chamar o quê. Toda requisição passa por aqui antes do controller:
 * sem token válido, a resposta é 401 e o controller nem fica sabendo.
 */
@Configuration
@EnableConfigurationProperties(PropriedadesDoToken.class)
public class ConfiguracaoDeSeguranca {

    /** Quem assina o token (o login) e quem confere (o filtro) precisam concordar nisso. */
    public static final String EMISSOR = "flyrpg";

    /**
     * O navegador só carrega o que é do próprio site: um texto malicioso numa ficha não consegue rodar código
     * nem mandar dados para fora. "blob:" são o retrato e o mapa, que as telas buscam com o token.
     */
    static final String POLITICA_DE_CONTEUDO = "default-src 'self'; img-src 'self' blob:; object-src 'none'; "
            + "base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

    @Bean
    SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                // Sem cookie de sessão: o token vai no cabeçalho, então não há CSRF a evitar
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Em https, o Spring também manda o HSTS: o navegador não volta para o http
                .headers(cabecalhos -> cabecalhos.addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(
                        // O Swagger desenha os ícones de um jeito que a política barra, e fica desligado na publicação
                        new NegatedRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/swagger-ui/**")),
                        new ContentSecurityPolicyHeaderWriter(POLITICA_DE_CONTEUDO))))
                .authorizeHttpRequests(pedidos -> pedidos
                        .requestMatchers(HttpMethod.POST, "/api/contas", "/api/contas/login").permitAll()
                        // O conteúdo do SRD é público
                        .requestMatchers(HttpMethod.GET, "/api/compendio/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // A mesa ao vivo confere o token sozinha, na entrada (o navegador não manda cabeçalho no WebSocket)
                        .requestMatchers("/ws/**").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        // Fora de /api só existem os arquivos das telas: quem abre o site ainda não entrou
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/**").permitAll()
                        .anyRequest().authenticated())
                // Confere o "Authorization: Bearer ..." de cada requisição
                .oauth2ResourceServer(servidor -> servidor.jwt(Customizer.withDefaults()));
        return http.build();
    }

    @Bean
    SecretKey chaveDoToken(PropriedadesDoToken propriedades) {
        return new SecretKeySpec(propriedades.segredo().getBytes(UTF_8), "HmacSHA256");
    }

    @Bean
    JwtEncoder codificadorDeToken(SecretKey chave) {
        return NimbusJwtEncoder.withSecretKey(chave).build();
    }

    @Bean
    JwtDecoder decodificadorDeToken(SecretKey chave, OAuth2TokenValidator<Jwt> aindaVale) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder.withSecretKey(chave)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        // Além da assinatura: o prazo, se fomos nós que emitimos e, por último, se o login ainda vale (ConferenciaDoLogin).
        // Cada conferência só roda se a anterior passou
        OAuth2TokenValidator<Jwt> prazoEEmissor = JwtValidators.createDefaultWithIssuer(EMISSOR);
        decodificador.setJwtValidator(token -> {
            OAuth2TokenValidatorResult resultado = prazoEEmissor.validate(token);
            return resultado.hasErrors() ? resultado : aindaVale.validate(token);
        });
        return decodificador;
    }

    /** BCrypt, com o prefixo {bcrypt} no hash: dá pra trocar de algoritmo no futuro. */
    @Bean
    PasswordEncoder codificadorDeSenha() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
