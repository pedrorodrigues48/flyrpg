package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import br.com.flyrpg.regras.dnd5e.Turnos.Participante;
import br.com.flyrpg.regras.dnd5e.Turnos.Vez;
import java.util.List;
import org.junit.jupiter.api.Test;

class TurnosTest {

    private static final Participante ANA = new Participante(1, 15, true);
    private static final Participante BIA = new Participante(2, 20, true);
    private static final Participante GOBLIN = new Participante(3, 15, true);
    private static final Participante SEM_INICIATIVA = new Participante(4, null, true);

    @Test
    void maiorIniciativaPrimeiroEEmpatePorQuemEntrouAntes() {
        var ordem = Turnos.ordenar(List.of(GOBLIN, SEM_INICIATIVA, ANA, BIA));
        assertEquals(List.of(2L, 1L, 3L, 4L), ordem.stream().map(Participante::id).toList());
    }

    @Test
    void oPrimeiroTurnoEDeQuemTemAMaiorIniciativa() {
        assertEquals(new Vez(2L, 1), Turnos.proxima(List.of(ANA, BIA, GOBLIN), null, 1));
    }

    @Test
    void passaAVezEAAcrescentaARodadaAoDarAVolta() {
        var todos = List.of(ANA, BIA, GOBLIN);
        assertEquals(new Vez(1L, 1), Turnos.proxima(todos, 2L, 1));
        assertEquals(new Vez(3L, 1), Turnos.proxima(todos, 1L, 1));
        assertEquals(new Vez(2L, 2), Turnos.proxima(todos, 3L, 1));
    }

    @Test
    void pulaQuemEstaForaDoCombate() {
        var morto = new Participante(1, 15, false);
        assertEquals(new Vez(3L, 1), Turnos.proxima(List.of(morto, BIA, GOBLIN), 2L, 1));
        assertEquals(new Vez(2L, 2), Turnos.proxima(List.of(morto, BIA, GOBLIN), 3L, 1));
    }

    @Test
    void semNinguemParaJogarAVezFicaVazia() {
        assertNull(Turnos.proxima(List.of(SEM_INICIATIVA), null, 1).participanteId());
        assertNull(Turnos.proxima(List.of(new Participante(1, 10, false)), null, 3).participanteId());
        assertNull(Turnos.proxima(List.of(), null, 1).participanteId());
    }

    @Test
    void quemSaiDoCombateNaVezNaoTravaAOrdem() {
        // O id 9 (da vez) foi removido: começa do primeiro da ordem
        assertEquals(new Vez(2L, 1), Turnos.proxima(List.of(ANA, BIA), 9L, 1));
    }

    @Test
    void faixaDeMonstroMorreAZeroPv() {
        assertEquals(FaixaDePv.MORTO, FaixaDePv.deMonstro(0, 7));
        assertEquals(FaixaDePv.CRITICO, FaixaDePv.deMonstro(1, 7));
        assertEquals(FaixaDePv.BAIXO, FaixaDePv.deMonstro(3, 7));
        assertEquals(FaixaDePv.CHEIO, FaixaDePv.deMonstro(7, 7));
    }
}
