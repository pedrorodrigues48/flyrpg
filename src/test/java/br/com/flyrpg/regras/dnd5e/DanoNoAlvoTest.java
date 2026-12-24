package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.regras.dnd5e.DanoNoAlvo.Aplicada;
import br.com.flyrpg.regras.dnd5e.DanoNoAlvo.Parcela;
import br.com.flyrpg.regras.dnd5e.Defesa.Qualidade;
import br.com.flyrpg.regras.dnd5e.Defesa.Quando;
import br.com.flyrpg.regras.dnd5e.Defesa.Tipo;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DanoNoAlvoTest {

    private static final Defesa IMUNE_A_FOGO = new Defesa(Tipo.IMUNE, Set.of(TipoDeDano.FOGO), Quando.SEMPRE);
    private static final Defesa RESISTE_A_FRIO = new Defesa(Tipo.RESISTENTE, Set.of(TipoDeDano.FRIO), Quando.SEMPRE);
    private static final Defesa FRACO_CONTRA_FRIO = new Defesa(Tipo.VULNERAVEL, Set.of(TipoDeDano.FRIO), Quando.SEMPRE);

    private static int sofrido(int valor, TipoDeDano tipo, boolean metade, Defesa... defesas) {
        return DanoNoAlvo.calcular(List.of(new Parcela(valor, tipo)), metade, List.of(defesas), Set.of())
                .getFirst().sofrido();
    }

    @Test
    void semDefesaOAlvoSofreTudo() {
        assertThat(sofrido(9, TipoDeDano.CORTANTE, false, IMUNE_A_FOGO, RESISTE_A_FRIO)).isEqualTo(9);
    }

    @Test
    void resistenciaCortaPelaMetadeArredondandoParaBaixo() {
        assertThat(sofrido(9, TipoDeDano.FRIO, false, RESISTE_A_FRIO)).isEqualTo(4);
        assertThat(sofrido(1, TipoDeDano.FRIO, false, RESISTE_A_FRIO)).isZero();
    }

    @Test
    void vulnerabilidadeDobraEImunidadeZera() {
        assertThat(sofrido(9, TipoDeDano.FRIO, false, FRACO_CONTRA_FRIO)).isEqualTo(18);
        assertThat(sofrido(50, TipoDeDano.FOGO, false, IMUNE_A_FOGO)).isZero();
    }

    /** O exemplo do SRD é parecido: 25 com resistência vira 12, e só depois dobra. */
    @Test
    void aResistenciaVemAntesDaVulnerabilidade() {
        assertThat(sofrido(25, TipoDeDano.FRIO, false, FRACO_CONTRA_FRIO, RESISTE_A_FRIO)).isEqualTo(24);
    }

    @Test
    void duasResistenciasAoMesmoDanoContamUmaVezSo() {
        assertThat(sofrido(20, TipoDeDano.FRIO, false, RESISTE_A_FRIO, Defesa.contraTudo(Tipo.RESISTENTE))).isEqualTo(10);
    }

    @Test
    void quemPassaNaSalvaguardaSofreMetadeEAindaResiste() {
        assertThat(sofrido(27, TipoDeDano.FOGO, true)).isEqualTo(13);
        assertThat(sofrido(27, TipoDeDano.FRIO, true, RESISTE_A_FRIO)).isEqualTo(6);
    }

    @Test
    void cadaTipoDeDanoTemAPropriaConta() {
        List<Aplicada> conta = DanoNoAlvo.calcular(
                List.of(new Parcela(8, TipoDeDano.CORTANTE), new Parcela(7, TipoDeDano.FOGO), new Parcela(5, TipoDeDano.FRIO)),
                false, List.of(IMUNE_A_FOGO, RESISTE_A_FRIO), Set.of());

        assertThat(conta).extracting(Aplicada::sofrido).containsExactly(8, 0, 2);
        assertThat(conta).extracting(Aplicada::defesas)
                .containsExactly(Set.of(), Set.of(Tipo.IMUNE), Set.of(Tipo.RESISTENTE));
    }

    /** Dano sem tipo só encontra a defesa que vale contra tudo. */
    @Test
    void danoSemTipoSoPassaPelaDefesaContraTudo() {
        assertThat(sofrido(10, null, false, IMUNE_A_FOGO)).isEqualTo(10);
        assertThat(sofrido(10, null, false, Defesa.contraTudo(Tipo.RESISTENTE))).isEqualTo(5);
    }

    @ParameterizedTest
    @CsvSource({
            // defesa, golpe comum, arma mágica, de prata, de adamante, magia
            "SEMPRE,                         true,  true,  true,  true,  true",
            "SO_NAO_MAGICO,                  true,  false, true,  true,  false",
            "SO_NAO_MAGICO_NEM_DE_PRATA,     true,  false, false, true,  false",
            "SO_NAO_MAGICO_NEM_DE_ADAMANTE,  true,  false, true,  false, false",
            "SO_DE_MAGIA,                    false, false, false, false, true",
            "SO_MAGICO_DE_CRIATURA_BOA,      false, false, false, false, false",
    })
    void cadaDefesaSabeDeQueGolpeProtege(Quando quando, boolean comum, boolean magico, boolean prata, boolean adamante,
                                         boolean deMagia) {
        Defesa defesa = new Defesa(Tipo.RESISTENTE, Set.of(TipoDeDano.CORTANTE), quando);
        assertThat(defesa.vale(TipoDeDano.CORTANTE, Set.of())).isEqualTo(comum);
        assertThat(defesa.vale(TipoDeDano.CORTANTE, Set.of(Qualidade.MAGICO))).isEqualTo(magico);
        assertThat(defesa.vale(TipoDeDano.CORTANTE, Set.of(Qualidade.PRATA))).isEqualTo(prata);
        assertThat(defesa.vale(TipoDeDano.CORTANTE, Set.of(Qualidade.ADAMANTE))).isEqualTo(adamante);
        assertThat(defesa.vale(TipoDeDano.CORTANTE, Set.of(Qualidade.DE_MAGIA))).isEqualTo(deMagia);
    }

    @Test
    void oRakshasaSoEhFracoContraArmaMagicaDeQuemEhBom() {
        Defesa defesa = new Defesa(Tipo.VULNERAVEL, Set.of(TipoDeDano.PERFURANTE), Quando.SO_MAGICO_DE_CRIATURA_BOA);
        assertThat(defesa.vale(TipoDeDano.PERFURANTE, Set.of(Qualidade.MAGICO, Qualidade.DE_CRIATURA_BOA))).isTrue();
        assertThat(defesa.vale(TipoDeDano.PERFURANTE, Set.of(Qualidade.DE_CRIATURA_BOA))).isFalse();
    }

    @Test
    void defesaPrecisaDeTipoEDeDano() {
        assertThatThrownBy(() -> new Defesa(null, Set.of(TipoDeDano.FOGO), null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Defesa(Tipo.IMUNE, Set.of(), null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Parcela(-1, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
