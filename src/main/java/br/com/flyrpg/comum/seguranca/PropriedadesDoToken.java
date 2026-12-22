package br.com.flyrpg.comum.seguranca;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * As configurações "flyrpg.token.*" do application.yml.
 * Se o segredo informado for curto demais, a aplicação nem sobe; se não vier nenhum, um é sorteado.
 *
 * @param segredo  chave que assina os tokens (HS256 pede pelo menos 32 bytes)
 * @param validade quanto tempo o token vale depois do login
 */
@Validated
@ConfigurationProperties("flyrpg.token")
public record PropriedadesDoToken(
        @NotNull @Size(min = 32) String segredo,
        @NotNull Duration validade) {

    public PropriedadesDoToken {
        if (segredo == null || segredo.isBlank()) {
            segredo = sortear();
            LoggerFactory.getLogger(PropriedadesDoToken.class).warn(
                    "FLYRPG_TOKEN_SEGREDO não definido: usando uma chave sorteada. "
                            + "Os logins caem quando a API reiniciar (veja .env.example).");
        }
    }

    private static String sortear() {
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
