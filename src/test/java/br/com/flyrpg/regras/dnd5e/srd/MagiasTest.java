package br.com.flyrpg.regras.dnd5e.srd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.Conjuracao;
import br.com.flyrpg.regras.dnd5e.EscolaDeMagia;
import br.com.flyrpg.regras.dnd5e.Magia;

class MagiasTest {

    @Test
    void temAsMagiasDoCatalogo() {
        assertEquals(46, Magias.todas().size());
    }

    @Test
    void codigosNaoRepetem() {
        Set<String> codigos = new HashSet<>();
        for (Magia magia : Magias.todas()) {
            assertTrue(codigos.add(magia.codigo()), "repetido: " + magia.codigo());
        }
    }

    @Test
    void todaMagiaEhDeAlgumaClasseQueConjura() {
        Set<String> conjuradores = new HashSet<>();
        Conjuracoes.todas().forEach(c -> conjuradores.add(c.codigoDaClasse()));

        for (Magia magia : Magias.todas()) {
            assertFalse(magia.classes().isEmpty(), magia.codigo());
            assertTrue(conjuradores.containsAll(magia.classes()), magia.codigo() + " " + magia.classes());
        }
    }

    @Test
    void cadaConjuradorTemOpcoesSuficientesProComeco() {
        for (Conjuracao conjuracao : Conjuracoes.todas()) {
            String classe = conjuracao.codigoDaClasse();
            long truques = Magias.daClasse(classe, 0).size();
            long doPrimeiro = Magias.daClasse(classe, 1).size() - truques;

            assertTrue(truques >= conjuracao.truquesNo(1), classe + " precisa de " + conjuracao.truquesNo(1) + " truques");
            assertTrue(doPrimeiro >= 2, classe + " precisa de pelo menos 2 magias de 1º círculo");
        }
    }

    @Test
    void bolaDeFogoComoNoSrd() {
        Magia bola = Magias.porCodigo("bola-de-fogo").orElseThrow();

        assertEquals(3, bola.circulo());
        assertEquals(EscolaDeMagia.EVOCACAO, bola.escola());
        assertFalse(bola.concentracao());
        assertEquals(Set.of("feiticeiro", "mago"), bola.classes());
    }

    @Test
    void detectarMagiaTemConcentracaoEPodeSerRitual() {
        assertTrue(Magias.DETECTAR_MAGIA.concentracao());
        assertTrue(Magias.DETECTAR_MAGIA.ritual());
    }

    @Test
    void listaDaClasseRespeitaOCirculo() {
        List<Magia> doMago = Magias.daClasse("mago", 1);

        assertTrue(doMago.contains(Magias.MISSEIS_MAGICOS));
        assertFalse(doMago.contains(Magias.BOLA_DE_FOGO));
        assertFalse(doMago.contains(Magias.CURAR_FERIMENTOS));
    }

    @Test
    void truqueEhCirculoZero() {
        assertTrue(Magias.RAIO_DE_FOGO.truque());
        assertFalse(Magias.MISSEIS_MAGICOS.truque());
    }

    @Test
    void circuloForaDe0A9EhRecusado() {
        assertThrows(IllegalArgumentException.class,
                () -> new Magia("x", "X", 10, EscolaDeMagia.EVOCACAO, false, false, Set.of("mago")));
    }
}
