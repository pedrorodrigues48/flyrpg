package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.regras.op.DanoNoOp.Parcela;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DanoNoOpTest {

    private static final Condicoes PEDRA = Condicoes.de(List.of(Condicao.PETRIFICADO));

    private static Ameaca resisteACorte(int quanto) {
        return new Ameaca("", "Vulto", 20, Ameaca.Tamanho.MEDIO, Ameaca.Tipo.CRIATURA, null, 14, 30, 9,
                new Atributos(1, 1, 1, 1, 1), Map.of(), List.of(new Ameaca.DefesaDaAmeaca(
                Ameaca.DefesaDaAmeaca.Classe.RESISTENTE, Set.of(DanoDoOp.CORTE), quanto)), null, List.of(), "");
    }

    private static int total(List<DanoNoOp.Sofrido> conta) {
        return conta.stream().mapToInt(DanoNoOp.Sofrido::sofrido).sum();
    }

    @Test
    void oMesmoTipoDescontaUmaVezSo() {
        List<Parcela> golpe = List.of(new Parcela(8, DanoDoOp.CORTE), new Parcela(4, DanoDoOp.CORTE), new Parcela(3, DanoDoOp.FOGO));
        assertThat(total(DanoNoOp.naAmeaca(golpe, false, resisteACorte(5), Condicoes.NENHUMA))).isEqualTo(7 + 3);
    }

    @Test
    void aMetadeVemAntesDaResistencia() {
        assertThat(DanoNoOp.naAmeaca(List.of(new Parcela(13, DanoDoOp.CORTE)), true, resisteACorte(5), Condicoes.NENHUMA))
                .containsExactly(new DanoNoOp.Sofrido(DanoDoOp.CORTE, 6, 1));
    }

    /** Regra da 1.3: perda de vida é diferente de dano. */
    @Test
    void aPerdaDeVidaPassaPorTodaResistencia() {
        List<Parcela> perda = List.of(new Parcela(12, DanoDoOp.PERDA_DE_VIDA));
        assertThat(total(DanoNoOp.noAgente(perda, false, PEDRA.resistenciaADano()))).isEqualTo(12);
        assertThat(total(DanoNoOp.naAmeaca(perda, false, resisteACorte(5), PEDRA))).isEqualTo(12);
    }

    @Test
    void petrificadoResisteATudoMenosAoMental() {
        List<Parcela> golpe = List.of(new Parcela(12, null), new Parcela(12, DanoDoOp.MENTAL));
        assertThat(DanoNoOp.noAgente(golpe, false, PEDRA.resistenciaADano())).extracting(DanoNoOp.Sofrido::sofrido).containsExactly(2, 12);
        assertThat(total(DanoNoOp.naAmeaca(List.of(new Parcela(12, DanoDoOp.CORTE)), false, resisteACorte(5), PEDRA)))
                .as("vale a maior, não a soma").isEqualTo(2);
    }
}
