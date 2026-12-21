package br.com.flyrpg.comum.seguranca;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * As configurações "flyrpg.token.*" do application.yml.
 * Se o segredo for curto demais, a aplicação nem sobe.
 *
 * @param segredo  chave que assina os tokens (HS256 pede pelo menos 32 bytes)
 * @param validade quanto tempo o token vale depois do login
 */
@Validated
@ConfigurationProperties("flyrpg.token")
public record PropriedadesDoToken(
        @NotNull @Size(min = 32) String segredo,
        @NotNull Duration validade) {
}
