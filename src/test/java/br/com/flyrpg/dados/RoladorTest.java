package br.com.flyrpg.dados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.flyrpg.dados.Rolagem.DadoRolado;

class RoladorTest {

    private Rolador roladorQueTira(int... valores) {
        return new Rolador(new FonteFixa(valores));
    }

    @Test
    void totalEhASomaDosDadosMaisOBonus() {
        Rolagem rolagem = roladorQueTira(4, 5).rolar("2d6+3");

        assertEquals(12, rolagem.total());
        assertEquals("2d6+3", rolagem.expressao());
    }

    @Test
    void dadoComSinalDeMenosSubtrai() {
        Rolagem rolagem = roladorQueTira(10, 3).rolar("1d20-1d4");

        assertEquals(7, rolagem.total());
    }

    @Test
    void vantagemRolaDoisD20EFicaComOMaior() {
        Rolagem rolagem = roladorQueTira(7, 15).rolar("1d20+5", Modo.VANTAGEM);

        assertEquals(20, rolagem.total());
        assertEquals(List.of(
                new DadoRolado(20, 7, 1, true),
                new DadoRolado(20, 15, 1, false)), rolagem.dados());
    }

    @Test
    void desvantagemRolaDoisD20EFicaComOMenor() {
        Rolagem rolagem = roladorQueTira(7, 15).rolar("1d20+5", Modo.DESVANTAGEM);

        assertEquals(12, rolagem.total());
        assertEquals(List.of(
                new DadoRolado(20, 7, 1, false),
                new DadoRolado(20, 15, 1, true)), rolagem.dados());
    }

    @Test
    void empateNaVantagemDescartaSoUmDado() {
        Rolagem rolagem = roladorQueTira(9, 9).rolar("1d20", Modo.VANTAGEM);

        assertEquals(9, rolagem.total());
        assertEquals(1, rolagem.dados().stream().filter(DadoRolado::descartado).count());
    }

    @Test
    void vantagemSemExatamenteUmD20EhRecusada() {
        Rolador rolador = roladorQueTira();

        assertThrows(IllegalArgumentException.class, () -> rolador.rolar("2d6", Modo.VANTAGEM));
        assertThrows(IllegalArgumentException.class, () -> rolador.rolar("2d20", Modo.DESVANTAGEM));
    }

    @Test
    void vinteNoD20QueValeuEhVinteNatural() {
        assertTrue(roladorQueTira(20).rolar("1d20+2").vinteNatural());
        assertTrue(roladorQueTira(20, 3).rolar("1d20", Modo.VANTAGEM).vinteNatural());
        assertFalse(roladorQueTira(20, 3).rolar("1d20", Modo.DESVANTAGEM).vinteNatural());
    }

    @Test
    void umNoD20QueValeuEhUmNatural() {
        assertTrue(roladorQueTira(1).rolar("1d20+7").umNatural());
        assertFalse(roladorQueTira(1, 12).rolar("1d20", Modo.VANTAGEM).umNatural());
        assertFalse(roladorQueTira(1).rolar("1d6").umNatural());
    }

    @Test
    void fonteQueDevolveNumeroImpossivelEhRecusada() {
        assertThrows(IllegalStateException.class, () -> roladorQueTira(7).rolar("1d6"));
    }
}
