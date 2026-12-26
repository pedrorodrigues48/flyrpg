package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TesteDoAgenteTest {

    @Test
    void rolaTantosD20QuantoOAtributoEFicaOMaior() {
        Teste teste = Teste.de(3, 0, 5);
        assertThat(teste.expressao()).isEqualTo("3d20+5");
        assertThat(teste.ficaOMenor()).isFalse();
    }

    @Test
    void comAtributo0Rola2D20EFicaOMenor() {
        Teste teste = Teste.de(0, 0, 5);
        assertThat(teste.expressao()).isEqualTo("2d20+5");
        assertThat(teste.ficaOMenor()).isTrue();
    }

    @Test
    void penalidadeAbaixoDeZeroRolaMaisDadosEFicaOMenor() {
        assertThat(Teste.de(1, -2, 0)).isEqualTo(new Teste(3, true, 0));
        assertThat(Teste.de(3, -1, 0)).isEqualTo(new Teste(2, false, 0));
    }

    @Test
    void umaAjudaDoMomentoCorrigeOsDados() {
        assertThat(Teste.de(1, -2, 0).com(2, 5)).isEqualTo(new Teste(1, false, 5));
        assertThat(Teste.de(2, 0, 5).com(-2, -5)).isEqualTo(new Teste(2, true, 0));
    }

    @Test
    void sao28PericiasDezSoComTreino() {
        assertThat(Pericia.values()).hasSize(28);
        assertThat(Pericia.values()).filteredOn(Pericia::soTreinada).containsExactlyInAnyOrder(Pericia.ADESTRAMENTO,
                Pericia.ARTES, Pericia.CIENCIAS, Pericia.CRIME, Pericia.OCULTISMO, Pericia.PILOTAGEM, Pericia.PROFISSAO,
                Pericia.RELIGIAO, Pericia.TATICA, Pericia.TECNOLOGIA);
        assertThat(Pericia.values()).filteredOn(Pericia::sofreComCarga)
                .containsExactly(Pericia.ACROBACIA, Pericia.CRIME, Pericia.FURTIVIDADE);
    }

    @Test
    void osGrausDao5DezE15ENascemNosNex35E70() {
        assertThat(Treino.values()).extracting(Treino::bonus).containsExactly(0, 5, 10, 15);
        assertThat(Treino.VETERANO.nexMinimo()).isEqualTo(35);
        assertThat(Treino.EXPERT.nexMinimo()).isEqualTo(70);
    }

    @Test
    void osElementosSeVencemEmCirculo() {
        assertThat(Elemento.SANGUE.fraquezaDe()).contains(Elemento.MORTE);
        assertThat(Elemento.MORTE.fraquezaDe()).contains(Elemento.ENERGIA);
        assertThat(Elemento.ENERGIA.fraquezaDe()).contains(Elemento.CONHECIMENTO);
        assertThat(Elemento.CONHECIMENTO.fraquezaDe()).contains(Elemento.SANGUE);
        assertThat(Elemento.MEDO.fraquezaDe()).isEmpty();
    }
}
