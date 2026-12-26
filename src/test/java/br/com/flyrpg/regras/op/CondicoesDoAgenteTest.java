package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CondicoesDoAgenteTest {

    @ParameterizedTest
    @CsvSource({"ABALADO,APAVORADO", "FRACO,DEBILITADO", "DEBILITADO,INCONSCIENTE", "FATIGADO,EXAUSTO",
            "EXAUSTO,INCONSCIENTE", "FRUSTRADO,ESMORECIDO"})
    void receberDeNovoPiora(Condicao primeira, Condicao pior) {
        assertThat(so(primeira).aplicar(primeira).marcadas()).containsExactly(pior);
    }

    @Test
    void asOutrasNaoPioram() {
        assertThat(so(Condicao.LENTO).aplicar(Condicao.LENTO).marcadas()).containsExactly(Condicao.LENTO);
    }

    @Test
    void umaTrazAsOutras() {
        assertThat(so(Condicao.EXAUSTO).comAsQueVemJunto()).containsExactlyInAnyOrder(Condicao.EXAUSTO, Condicao.DEBILITADO,
                Condicao.LENTO, Condicao.VULNERAVEL);
        assertThat(so(Condicao.PETRIFICADO).comAsQueVemJunto()).containsExactlyInAnyOrder(Condicao.PETRIFICADO,
                Condicao.INCONSCIENTE, Condicao.INDEFESO, Condicao.DESPREVENIDO);
    }

    @ParameterizedTest
    @CsvSource({"VULNERAVEL,2", "DESPREVENIDO,5", "INDEFESO,10", "INCONSCIENTE,10", "AGARRADO,5", "FASCINADO,0"})
    void tiramDefesaSemSomar(Condicao condicao, int quanto) {
        assertThat(so(condicao).defesa()).isEqualTo(quanto);
    }

    @ParameterizedTest
    @CsvSource({"ABALADO,LUTA,1", "ABALADO,VONTADE,1", "APAVORADO,OCULTISMO,2", "FRACO,FORTITUDE,1", "FRACO,VONTADE,0",
            "DEBILITADO,LUTA,2", "FRUSTRADO,MEDICINA,1", "FRUSTRADO,LUTA,0", "ESMORECIDO,PERCEPCAO,2", "CEGO,PONTARIA,2",
            "CEGO,FORTITUDE,0", "DESPREVENIDO,REFLEXOS,1", "FASCINADO,PERCEPCAO,2", "OFUSCADO,PERCEPCAO,1", "SURDO,INICIATIVA,2"})
    void tiramDadosDasPericias(Condicao condicao, Pericia pericia, int dados) {
        assertThat(so(condicao).dadosAMenosEm(pericia)).isEqualTo(dados);
    }

    @Test
    void efeitosIguaisNaoSomamValeOPior() {
        Condicoes varias = Condicoes.de(Set.of(Condicao.ABALADO, Condicao.DEBILITADO, Condicao.VULNERAVEL, Condicao.DESPREVENIDO));
        assertThat(varias.dadosAMenosEm(Pericia.LUTA)).isEqualTo(2);
        assertThat(varias.defesa()).isEqualTo(5);
    }

    @Test
    void caidoAtrapalhaSoOAtaqueCorpoACorpo() {
        assertThat(so(Condicao.CAIDO).dadosAMenosNoAtaque(Pericia.LUTA, true)).isEqualTo(2);
        assertThat(so(Condicao.CAIDO).dadosAMenosNoAtaque(Pericia.PONTARIA, false)).isZero();
        assertThat(so(Condicao.OFUSCADO).dadosAMenosNoAtaque(Pericia.PONTARIA, false)).isEqualTo(1);
    }

    @Test
    void tiramDadosDosTestesDeAtributo() {
        assertThat(so(Condicao.FRACO).dadosAMenosEm(Atributo.VIGOR)).isEqualTo(1);
        assertThat(so(Condicao.FRACO).dadosAMenosEm(Atributo.INTELECTO)).isZero();
        assertThat(so(Condicao.ESMORECIDO).dadosAMenosEm(Atributo.PRESENCA)).isEqualTo(2);
        assertThat(so(Condicao.ABALADO).dadosAMenosEm(Atributo.FORCA)).isEqualTo(1);
        // Este só atrapalha as perícias
        assertThat(so(Condicao.APAVORADO).dadosAMenosEm(Atributo.FORCA)).isZero();
    }

    @Test
    void mudamODeslocamento() {
        assertThat(so(Condicao.LENTO).deslocamento(9)).isEqualTo(4.5);
        assertThat(so(Condicao.LENTO).deslocamento(6)).isEqualTo(3);
        assertThat(so(Condicao.CAIDO).deslocamento(9)).isEqualTo(1.5);
        assertThat(so(Condicao.AGARRADO).deslocamento(9)).isZero();
    }

    @Test
    void alquebradoPagaMaisEPetrificadoResiste() {
        assertThat(so(Condicao.ALQUEBRADO).peAMais()).isEqualTo(1);
        assertThat(so(Condicao.PETRIFICADO).resistenciaADano()).isEqualTo(10);
    }

    @Test
    void algumasNaoDeixamAgir() {
        assertThat(so(Condicao.ATORDOADO).naoAge()).isTrue();
        assertThat(so(Condicao.PETRIFICADO).naoAge()).isTrue();
        assertThat(so(Condicao.CAIDO).naoAge()).isFalse();
    }

    private static Condicoes so(Condicao condicao) {
        return Condicoes.de(Set.of(condicao));
    }
}
