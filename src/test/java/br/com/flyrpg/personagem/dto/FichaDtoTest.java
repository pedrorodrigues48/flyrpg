package br.com.flyrpg.personagem.dto;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.regras.dnd5e.srd.Progressoes;
import org.junit.jupiter.api.Test;

class FichaDtoTest {

    @Test
    void noNivelMaximoNaoTemProximoNivel() {
        assertThat(FichaDto.ProximoNivel.depoisDo(20, 20, Progressoes.GUERREIRO, null)).isNull();
    }

    @Test
    void doNivel18O19DaAumentoDeAtributo() {
        FichaDto.ProximoNivel proximo = FichaDto.ProximoNivel.depoisDo(18, 18, Progressoes.MAGO, null);

        assertThat(proximo.nivel()).isEqualTo(19);
        assertThat(proximo.daAumentoDeAtributo()).isTrue();
    }
}
