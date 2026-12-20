package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.ProgressaoDeClasse.AUMENTO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.ProgressaoDeClasse;

class ProgressoesTest {

    @Test
    void todaClasseDoSrdTemProgressao() {
        assertEquals(12, Progressoes.todas().size());
        for (Classe classe : Classes.todas()) {
            assertEquals(classe.codigo(), Progressoes.da(classe).codigoDaClasse());
        }
    }

    @Test
    void todaClasseGanhaAlgoNoNivel1() {
        for (ProgressaoDeClasse progressao : Progressoes.todas()) {
            assertFalse(progressao.ganhosNo(1).isEmpty(), progressao.codigoDaClasse());
        }
    }

    @Test
    void quaseTodasDaoAumentoNos4_8_12_16_19() {
        for (ProgressaoDeClasse progressao : Progressoes.todas()) {
            if (progressao == Progressoes.GUERREIRO || progressao == Progressoes.LADINO) {
                continue;
            }
            assertEquals(ProgressaoDeClasse.AUMENTOS_PADRAO, progressao.niveisDeAumentoDeAtributo(),
                    progressao.codigoDaClasse());
        }
    }

    @Test
    void guerreiroGanhaAumentoTambemNo6ENo14() {
        assertEquals(Set.of(4, 6, 8, 12, 14, 16, 19), Progressoes.GUERREIRO.niveisDeAumentoDeAtributo());
        assertTrue(Progressoes.GUERREIRO.daAumentoNo(6));
        assertFalse(Progressoes.MAGO.daAumentoNo(6));
    }

    @Test
    void ladinoGanhaAumentoTambemNo10() {
        assertEquals(Set.of(4, 8, 10, 12, 16, 19), Progressoes.LADINO.niveisDeAumentoDeAtributo());
    }

    @Test
    void oAumentoApareceNaListaDeGanhos() {
        assertEquals(List.of(AUMENTO), Progressoes.MAGO.ganhosNo(4));
        assertEquals(List.of("Queda Lenta", AUMENTO), Progressoes.MONGE.ganhosNo(4));
    }

    @Test
    void nivelSemNadaNovoDevolveListaVazia() {
        assertEquals(List.of(), Progressoes.MAGO.ganhosNo(3));
    }

    @Test
    void ladinoGanhaEspecializacaoNo1ENo6() {
        assertTrue(Progressoes.LADINO.ganhosNo(1).contains("Especialização"));
        assertTrue(Progressoes.LADINO.ganhosNo(6).contains("Especialização"));
    }

    @Test
    void recusaNivelForaDe1A20() {
        assertThrows(IllegalArgumentException.class, () -> Progressoes.MAGO.ganhosNo(0));
        assertThrows(IllegalArgumentException.class, () -> Progressoes.MAGO.daAumentoNo(21));
    }

    @Test
    void aListaDeGanhosNaoPodeSerAlterada() {
        List<String> ganhos = Progressoes.BARBARO.ganhosNo(1);
        assertThrows(UnsupportedOperationException.class, () -> ganhos.add("Voar"));
    }
}
