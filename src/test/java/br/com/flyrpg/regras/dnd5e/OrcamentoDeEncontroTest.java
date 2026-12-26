package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro.Dificuldade;
import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro.Orcamento;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrcamentoDeEncontroTest {

    /** A tabela "XP Budget per Character" do SRD 5.2, linha por linha. */
    @ParameterizedTest(name = "nível {0}: {1} / {2} / {3}")
    @CsvSource({
            " 1,   50,    75,   100",
            " 2,  100,   150,   200",
            " 3,  150,   225,   400",
            " 4,  250,   375,   500",
            " 5,  500,   750,  1100",
            " 6,  600,  1000,  1400",
            " 7,  750,  1300,  1700",
            " 8, 1000,  1700,  2100",
            " 9, 1300,  2000,  2600",
            "10, 1600,  2300,  3100",
            "11, 1900,  2900,  4100",
            "12, 2200,  3700,  4700",
            "13, 2600,  4200,  5400",
            "14, 2900,  4900,  6200",
            "15, 3300,  5400,  7800",
            "16, 3800,  6100,  9800",
            "17, 4500,  7200, 11700",
            "18, 5000,  8700, 14200",
            "19, 5500, 10700, 17200",
            "20, 6400, 13200, 22000"})
    void cadaNivelTemOOrcamentoDaTabela(int nivel, int baixa, int moderada, int alta) {
        assertEquals(new Orcamento(baixa, moderada, alta), OrcamentoDeEncontro.doNivel(nivel));
    }

    @Test
    void oOrcamentoDoGrupoSomaOsPersonagens() {
        var grupo = OrcamentoDeEncontro.doGrupo(List.of(1, 1, 3, 5));
        assertEquals(50 + 50 + 150 + 500, grupo.baixa());
        assertEquals(75 + 75 + 225 + 750, grupo.moderada());
        assertEquals(100 + 100 + 400 + 1_100, grupo.alta());
    }

    @Test
    void aDificuldadeSobeComOXpDosMonstros() {
        // Quatro personagens de nível 1: baixa 200, moderada 300, alta 400
        List<Integer> grupo = List.of(1, 1, 1, 1);
        assertEquals(Dificuldade.FACIL, OrcamentoDeEncontro.avaliar(grupo, 199).dificuldade());
        assertEquals(Dificuldade.BAIXA, OrcamentoDeEncontro.avaliar(grupo, 200).dificuldade());
        assertEquals(Dificuldade.MODERADA, OrcamentoDeEncontro.avaliar(grupo, 300).dificuldade());
        assertEquals(Dificuldade.ALTA, OrcamentoDeEncontro.avaliar(grupo, 400).dificuldade());
        assertEquals(Dificuldade.ALTA, OrcamentoDeEncontro.avaliar(grupo, 5_000).dificuldade());
    }

    @Test
    void aTabelaCresceComONivel() {
        for (int nivel = 2; nivel <= 20; nivel++) {
            var antes = OrcamentoDeEncontro.doNivel(nivel - 1);
            var agora = OrcamentoDeEncontro.doNivel(nivel);
            assertEquals(true, agora.baixa() > antes.baixa() && agora.moderada() > antes.moderada()
                    && agora.alta() > antes.alta(), "nível " + nivel);
            assertEquals(true, agora.baixa() < agora.moderada() && agora.moderada() < agora.alta());
        }
    }

    @Test
    void semGrupoOuComNivelInvalidoRecusa() {
        assertThrows(RegraVioladaException.class, () -> OrcamentoDeEncontro.avaliar(List.of(), 100));
        assertThrows(IllegalArgumentException.class, () -> OrcamentoDeEncontro.doNivel(0));
        assertThrows(IllegalArgumentException.class, () -> OrcamentoDeEncontro.doNivel(21));
    }
}
