package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro.Dificuldade;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrcamentoDeEncontroTest {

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
