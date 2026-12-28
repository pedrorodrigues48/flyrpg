package br.com.flyrpg.comum;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.comum.BancoDaPublicacao.Conexao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BancoDaPublicacaoTest {

    @Test
    @DisplayName("O usuário e a senha saem do endereço, e o resto fica")
    void separaASenha() {
        Conexao conexao = BancoDaPublicacao.separar("jdbc:postgresql://banco/fly?user=ana&password=a%26b&sslmode=require");

        assertThat(conexao.getJdbcUrl()).isEqualTo("jdbc:postgresql://banco/fly?sslmode=require");
        assertThat(conexao.getUsername()).isEqualTo("ana");
        assertThat(conexao.getPassword()).isEqualTo("a&b");
        assertThat(conexao.toString()).doesNotContain("a&b");
    }

    @ParameterizedTest
    @DisplayName("Um endereço errado não sobe, e o erro não mostra a senha")
    @ValueSource(strings = {"", "postgresql://ana:segredo@banco/fly", "jdbc:postgresql://ana:segredo@banco/fly?sslmode=require",
            "jdbc:postgresql://banco/fly?password=segredo", "jdbc:postgresql://banco/fly?user=ana&password=segredo%zz"})
    void enderecoErrado(String endereco) {
        assertThatThrownBy(() -> BancoDaPublicacao.separar(endereco))
                .hasMessageContaining("SPRING_DATASOURCE_URL")
                .hasMessageNotContaining("segredo")
                .hasNoCause();
    }
}
