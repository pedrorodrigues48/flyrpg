package br.com.flyrpg.regras.dnd5e.srd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.dnd5e.NivelDeDesafio;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class MonstrosTest {

    private static final Pattern DADOS = Pattern.compile("(\\d+)d(\\d+)([+-]\\d+)?");

    @Test
    void oPvMedioBateComOsDadosDeVida() {
        for (Monstro monstro : Monstros.todos()) {
            Matcher dados = DADOS.matcher(monstro.dadosDeVida());
            assertTrue(dados.matches(), "Fórmula inválida: " + monstro.codigo());
            int quantidade = Integer.parseInt(dados.group(1));
            int faces = Integer.parseInt(dados.group(2));
            int bonus = dados.group(3) == null ? 0 : Integer.parseInt(dados.group(3));
            assertEquals(quantidade * (faces + 1) / 2 + bonus, monstro.pv(), "PV de " + monstro.nome());
        }
    }

    @Test
    void oBonusDosDadosDeVidaSegueAConstituicao() {
        for (Monstro monstro : Monstros.todos()) {
            Matcher dados = DADOS.matcher(monstro.dadosDeVida());
            dados.matches();
            int quantidade = Integer.parseInt(dados.group(1));
            int bonus = dados.group(3) == null ? 0 : Integer.parseInt(dados.group(3));
            int modDeCon = Math.floorDiv(monstro.atributos().constituicao() - 10, 2);
            assertEquals(quantidade * modDeCon, bonus, "Bônus de PV de " + monstro.nome());
        }
    }

    @Test
    void oCatalogoNaoRepeteCodigoENenhumMonstroEstaVazio() {
        var codigos = new HashSet<String>();
        for (Monstro monstro : Monstros.todos()) {
            assertTrue(codigos.add(monstro.codigo()), "Código repetido: " + monstro.codigo());
            assertFalse(monstro.acoes().isBlank(), "Sem ações: " + monstro.nome());
        }
        assertTrue(Monstros.porCodigo("goblin").isPresent());
        assertTrue(Monstros.porCodigo("nao-existe").isEmpty());
    }

    @Test
    void oXpVemDaTabelaDoNivelDeDesafio() {
        assertEquals(50, Monstros.porCodigo("goblin").orElseThrow().xp());
        assertEquals(1_800, Monstros.porCodigo("troll").orElseThrow().xp());
        assertEquals(10, NivelDeDesafio.xp("0"));
        assertEquals(155_000, NivelDeDesafio.xp("30"));
    }

    @Test
    void ndDesconhecidoNaoVale() {
        assertFalse(NivelDeDesafio.valido("1/3"));
        assertThrows(IllegalArgumentException.class, () -> NivelDeDesafio.xp("31"));
        assertThrows(IllegalArgumentException.class, () -> new Monstro("x", "X", "Médio", "Fera", "Neutro", 10, 1,
                "1d4", 30, new Atributos(10, 10, 10, 10, 10, 10), "99", "Nada"));
    }
}
