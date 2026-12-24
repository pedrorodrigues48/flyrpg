package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EfeitoTest {

    private static Efeito efeito(String tipo, String alvo, Integer valor) {
        return new Efeito(TipoDeEfeito.valueOf(tipo), alvo, valor);
    }

    @ParameterizedTest
    @CsvSource({
            "ATRIBUTO, FORCA, 2", "ATRIBUTO, CARISMA, -2", "CA, , 1", "ATAQUE, , 10", "DANO, , -10",
            "SALVAGUARDA, , 1", "SALVAGUARDA, DESTREZA, 1", "PERICIA, FURTIVIDADE, 5", "PV, , 500",
            "DESLOCAMENTO, , 10", "RESISTENCIA, FOGO, ", "USOS_POR_DESCANSO, CURTO, 1",
            "USOS_POR_DESCANSO, LONGO, 20", "MAGIA_CONCEDIDA, luz, "})
    void aceitaCadaTipoComOAlvoEOValorQueElePede(String tipo, String alvo, Integer valor) {
        assertThat(efeito(tipo, alvo, valor).erros()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
            "ATRIBUTO, , 2", "ATRIBUTO, SORTE, 2", "CA, FORCA, 1", "CA, , 0", "CA, , 11", "CA, , ",
            "SALVAGUARDA, SORTE, 1", "PERICIA, , 1", "PV, , 501", "DESLOCAMENTO, , 121", "RESISTENCIA, , ",
            "RESISTENCIA, FOGO, 5", "USOS_POR_DESCANSO, LONGO, 0", "USOS_POR_DESCANSO, SEMANAL, 1",
            "MAGIA_CONCEDIDA, , "})
    void recusaAlvoOuValorQueNaoFazSentido(String tipo, String alvo, Integer valor) {
        assertThat(efeito(tipo, alvo, valor).erros()).isNotEmpty();
    }

    @Test
    void contaTudoOQueEstaErradoDeUmaVez() {
        assertThat(efeito("ATRIBUTO", "SORTE", 0).erros()).hasSize(2);
        assertThat(new Efeito(null, null, null).erros()).containsExactly("Escolha o tipo do efeito");
    }

    @Test
    void alvoEmBrancoEhOMesmoQueSemAlvo() {
        assertThat(efeito("CA", "  ", 1).erros()).isEmpty();
    }
}
