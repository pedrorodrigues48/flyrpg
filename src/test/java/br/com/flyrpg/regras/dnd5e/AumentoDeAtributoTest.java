package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.Atributo.CONSTITUICAO;
import static br.com.flyrpg.regras.dnd5e.Atributo.DESTREZA;
import static br.com.flyrpg.regras.dnd5e.Atributo.FORCA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class AumentoDeAtributoTest {

    /** FOR 15, DES 10, CON 16, INT 8, SAB 14, CAR 12 */
    private final Atributos thorin = new Atributos(15, 10, 16, 8, 14, 12);

    @Test
    void doisPontosEmUmAtributo() {
        AumentoDeAtributo aumento = AumentoDeAtributo.doisEm(CONSTITUICAO);

        assertEquals(List.of(), aumento.conferir(thorin));
        assertEquals(18, aumento.aplicar(thorin).constituicao());
        assertEquals(15, aumento.aplicar(thorin).forca());
    }

    @Test
    void umPontoEmCadaUmDeDoisAtributos() {
        Atributos depois = AumentoDeAtributo.umEmCada(FORCA, DESTREZA).aplicar(thorin);

        assertEquals(16, depois.forca());
        assertEquals(11, depois.destreza());
        assertEquals(16, depois.constituicao());
    }

    @Test
    void umEmCadaNoMesmoAtributoNaoVale() {
        assertThrows(IllegalArgumentException.class, () -> AumentoDeAtributo.umEmCada(FORCA, FORCA));
    }

    @Test
    void nenhumAtributoPassaDe20() {
        Atributos forte = thorin.com(FORCA, 19);

        List<String> erros = AumentoDeAtributo.doisEm(FORCA).conferir(forte);

        assertEquals(List.of("FOR passaria de 20 (ficaria 21)"), erros);
    }

    @Test
    void chegarExatamenteEm20Pode() {
        Atributos forte = thorin.com(FORCA, 19);

        AumentoDeAtributo aumento = AumentoDeAtributo.umEmCada(FORCA, DESTREZA);

        assertEquals(List.of(), aumento.conferir(forte));
        assertEquals(20, aumento.aplicar(forte).forca());
    }

    @Test
    void precisaDistribuirExatamenteDoisPontos() {
        List<String> umSo = new AumentoDeAtributo(Map.of(FORCA, 1)).conferir(thorin);
        List<String> tres = new AumentoDeAtributo(Map.of(FORCA, 2, DESTREZA, 1)).conferir(thorin);

        assertEquals(List.of("O aumento distribui exatamente 2 pontos, veio 1"), umSo);
        assertEquals(List.of("O aumento distribui exatamente 2 pontos, veio 3"), tres);
    }

    @Test
    void cadaAtributoGanhaUmOuDois() {
        List<String> erros = new AumentoDeAtributo(Map.of(FORCA, 3, DESTREZA, -1)).conferir(thorin);

        assertTrue(erros.contains("FOR só pode ganhar +1 ou +2, veio 3"), erros.toString());
        assertTrue(erros.contains("DES só pode ganhar +1 ou +2, veio -1"), erros.toString());
    }
}
