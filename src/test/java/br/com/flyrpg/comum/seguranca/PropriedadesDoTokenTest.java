package br.com.flyrpg.comum.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;

class PropriedadesDoTokenTest {

    private static final Duration DIA = Duration.ofHours(8);

    @Test
    void semSegredoSorteiaUmDiferenteACadaVez() {
        String um = new PropriedadesDoToken("", DIA).segredo();
        String outro = new PropriedadesDoToken(null, DIA).segredo();

        assertTrue(um.length() >= 32);
        assertNotEquals(um, outro);
    }

    @Test
    void comSegredoUsaOQueVeio() {
        String segredo = "x".repeat(40);
        assertEquals(segredo, new PropriedadesDoToken(segredo, DIA).segredo());
    }

    @ParameterizedTest
    @CsvSource({"31, false", "32, true"})
    void comSegredoCurtoAApiNaoSobe(int tamanho, boolean sobe) {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
                .withUserConfiguration(SoOToken.class)
                .withPropertyValues("flyrpg.token.segredo=" + "x".repeat(tamanho), "flyrpg.token.validade=8h")
                .run(api -> assertEquals(sobe, api.getStartupFailure() == null));
    }

    @Configuration
    @EnableConfigurationProperties(PropriedadesDoToken.class)
    static class SoOToken {
    }
}
