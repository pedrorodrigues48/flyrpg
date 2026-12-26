package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.regras.op.Nex.Ganho;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NexTest {

    @Test
    void sao20PassosDe5A99() {
        assertThat(IntStream.rangeClosed(1, 20).map(Nex::porcento)).startsWith(5, 10, 15).endsWith(90, 95, 99);
        assertThat(IntStream.rangeClosed(1, 20).map(p -> Nex.passo(Nex.porcento(p))))
                .containsExactlyElementsOf(IntStream.rangeClosed(1, 20).boxed().toList());
    }

    @Test
    void oLimiteDePePorTurnoEONumeroDoPasso() {
        assertThat(Nex.limiteDePe(Nex.passo(5))).isEqualTo(1);
        assertThat(Nex.limiteDePe(Nex.passo(50))).isEqualTo(10);
        assertThat(Nex.limiteDePe(Nex.passo(99))).isEqualTo(20);
    }

    @Test
    void oCustoMinimoPodePassarDoLimite() {
        assertThat(Nex.podeGastar(2, 2, 1)).isTrue();
        assertThat(Nex.podeGastar(3, 2, 1)).isFalse();
        assertThat(Nex.podeGastar(3, 2, 5)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"10,TRILHA", "40,TRILHA", "65,TRILHA", "99,TRILHA", "15,PODER", "30,PODER", "45,PODER", "60,PODER",
            "75,PODER", "90,PODER", "20,ATRIBUTO", "80,ATRIBUTO", "95,ATRIBUTO", "35,GRAU", "70,GRAU", "25,CLASSE",
            "55,CLASSE", "85,CLASSE"})
    void cadaPassoDaUmaCoisa(int nex, Ganho ganho) {
        assertThat(Nex.ganhosDo(Nex.passo(nex))).containsExactly(ganho);
    }

    @Test
    void no50VemAtributoEVersatilidade() {
        assertThat(Nex.ganhosDo(10)).containsExactly(Ganho.ATRIBUTO, Ganho.VERSATILIDADE);
    }

    @ParameterizedTest
    @CsvSource({"5,1", "20,1", "25,2", "50,2", "55,3", "80,3", "85,4", "99,4"})
    void oCirculoDosRituaisCresceNos25E55E85(int nex, int circulo) {
        assertThat(Nex.circuloMaximo(Nex.passo(nex))).isEqualTo(circulo);
    }

    @ParameterizedTest
    @CsvSource({"5,2,5", "25,3,10", "55,4,15", "85,5,20"})
    void oAtaqueEspecialMelhoraNosMesmosPassos(int nex, int pe, int bonus) {
        assertThat(HabilidadeDaClasse.usos(Classe.COMBATENTE, Nex.passo(nex)).getLast())
                .isEqualTo(new HabilidadeDaClasse.Uso(pe, bonus, null));
    }

    @ParameterizedTest
    @CsvSource({"5,2,1d6", "25,3,1d8", "55,4,1d10", "85,5,1d12"})
    void oPeritoSomaUmDadoMaior(int nex, int pe, String dado) {
        assertThat(HabilidadeDaClasse.usos(Classe.ESPECIALISTA, Nex.passo(nex)).getLast())
                .isEqualTo(new HabilidadeDaClasse.Uso(pe, 0, dado));
    }

    @ParameterizedTest
    @CsvSource({"0,RECRUTA", "19,RECRUTA", "20,OPERADOR", "50,AGENTE_ESPECIAL", "100,OFICIAL_DE_OPERACOES",
            "199,OFICIAL_DE_OPERACOES", "200,AGENTE_DE_ELITE"})
    void aPatenteVemDoPrestigio(int prestigio, Patente patente) {
        assertThat(Patente.com(prestigio)).isEqualTo(patente);
    }

    @Test
    void cadaPatenteDeixaLevarMaisItens() {
        assertThat(Patente.RECRUTA.porCategoria()).containsExactly(2, 0, 0, 0);
        assertThat(Patente.OPERADOR.porCategoria()).containsExactly(3, 1, 0, 0);
        assertThat(Patente.AGENTE_ESPECIAL.porCategoria()).containsExactly(3, 2, 1, 0);
        assertThat(Patente.OFICIAL_DE_OPERACOES.porCategoria()).containsExactly(3, 3, 2, 1);
        assertThat(Patente.AGENTE_DE_ELITE.porCategoria()).containsExactly(3, 3, 3, 2);
    }
}
