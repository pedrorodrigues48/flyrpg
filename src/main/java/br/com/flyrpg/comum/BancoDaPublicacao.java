package br.com.flyrpg.comum;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Na publicação, o endereço do banco vem com o usuário e a senha dentro (SPRING_DATASOURCE_URL).
 * As bibliotecas escrevem esse endereço no log, então a senha sai dele antes de chegar a elas.
 */
@Configuration
@Profile("publicado")
class BancoDaPublicacao {

    @Bean
    JdbcConnectionDetails conexaoComOBanco(@Value("${spring.datasource.url:}") String endereco) {
        return separar(endereco);
    }

    static Conexao separar(String endereco) {
        String[] partes = endereco.strip().split("\\?", 2);
        String usuario = null;
        String senha = null;
        List<String> resto = new ArrayList<>();
        for (String parametro : partes.length == 2 ? partes[1].split("&") : new String[0]) {
            if (parametro.startsWith("user=")) {
                usuario = valor(parametro);
            } else if (parametro.startsWith("password=")) {
                senha = valor(parametro);
            } else {
                resto.add(parametro);
            }
        }
        if (!partes[0].startsWith("jdbc:postgresql://") || partes[0].contains("@") || usuario == null || senha == null) {
            // Sem mostrar o que veio: pode ter a senha dentro
            throw new IllegalStateException("SPRING_DATASOURCE_URL precisa ser assim: "
                    + "jdbc:postgresql://SERVIDOR/BANCO?user=USUARIO&password=SENHA&sslmode=require");
        }
        return new Conexao(partes[0] + (resto.isEmpty() ? "" : "?" + String.join("&", resto)), usuario, senha);
    }

    private static String valor(String parametro) {
        String cru = parametro.substring(parametro.indexOf('=') + 1);
        try {
            return URLDecoder.decode(cru, UTF_8);
        } catch (IllegalArgumentException erro) {
            // A mensagem original repetiria um pedaço da senha
            throw new IllegalStateException("SPRING_DATASOURCE_URL tem um % sozinho no usuário ou na senha: escreva %25");
        }
    }

    record Conexao(String endereco, String usuario, String senha) implements JdbcConnectionDetails {

        @Override
        public String getJdbcUrl() {
            return endereco;
        }

        @Override
        public String getUsername() {
            return usuario;
        }

        @Override
        public String getPassword() {
            return senha;
        }

        @Override
        public String toString() {
            return endereco;
        }
    }
}
