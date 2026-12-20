package br.com.flyrpg.regras.dnd5e.srd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.Tamanho;

class CatalogoSrdTest {

    @Test
    void srdTemNoveRacasDozeClassesEUmAntecedente() {
        assertEquals(9, Racas.todas().size());
        assertEquals(12, Classes.todas().size());
        assertEquals(1, Antecedentes.todos().size());
    }

    @Test
    void anaoDaColinaGanhaConEsabEUmPvPorNivel() {
        Raca anao = Racas.porCodigo("anao-da-colina").orElseThrow();

        assertEquals(Map.of(Atributo.CONSTITUICAO, 2, Atributo.SABEDORIA, 1), anao.bonusDeAtributo());
        assertEquals(1, anao.pvExtraPorNivel());
        assertEquals(25, anao.deslocamento());
    }

    @Test
    void humanoGanhaMaisUmEmTudo() {
        Raca humano = Racas.porCodigo("humano").orElseThrow();

        for (Atributo atributo : Atributo.values()) {
            assertEquals(1, humano.bonusDeAtributo().get(atributo));
        }
    }

    @Test
    void halflingEGnomoSaoPequenos() {
        assertEquals(Tamanho.PEQUENO, Racas.HALFLING_PES_LEVES.tamanho());
        assertEquals(Tamanho.PEQUENO, Racas.GNOMO_DAS_ROCHAS.tamanho());
        assertEquals(Tamanho.MEDIO, Racas.HUMANO.tamanho());
    }

    @ParameterizedTest(name = "{0}: d{1}, salvaguardas {2} e {3}")
    @CsvSource({
            "barbaro, 12, FORCA, CONSTITUICAO",
            "bardo, 8, DESTREZA, CARISMA",
            "clerigo, 8, SABEDORIA, CARISMA",
            "druida, 8, INTELIGENCIA, SABEDORIA",
            "guerreiro, 10, FORCA, CONSTITUICAO",
            "monge, 8, FORCA, DESTREZA",
            "paladino, 10, SABEDORIA, CARISMA",
            "patrulheiro, 10, FORCA, DESTREZA",
            "ladino, 8, DESTREZA, INTELIGENCIA",
            "feiticeiro, 6, CONSTITUICAO, CARISMA",
            "bruxo, 8, SABEDORIA, CARISMA",
            "mago, 6, INTELIGENCIA, SABEDORIA"
    })
    void dadoDeVidaESalvaguardasDeCadaClasse(String codigo, int dado, Atributo s1, Atributo s2) {
        Classe classe = Classes.porCodigo(codigo).orElseThrow();

        assertEquals(dado, classe.dadoDeVida());
        assertEquals(Set.of(s1, s2), classe.salvaguardas());
    }

    @Test
    void bardoEscolheTresDeQualquerPericiaELadinoQuatro() {
        assertEquals(3, Classes.BARDO.periciasAEscolher());
        assertEquals(Pericia.values().length, Classes.BARDO.opcoesDePericia().size());
        assertEquals(4, Classes.LADINO.periciasAEscolher());
    }

    @Test
    void cadaClassePermiteEscolherAoMenosAsPericiasQuePede() {
        for (Classe classe : Classes.todas()) {
            assertTrue(classe.opcoesDePericia().size() >= classe.periciasAEscolher(), classe.nome());
        }
    }

    @Test
    void acolitoDaIntuicaoEReligiao() {
        assertEquals(Set.of(Pericia.INTUICAO, Pericia.RELIGIAO),
                Antecedentes.porCodigo("acolito").orElseThrow().pericias());
    }

    @Test
    void soOAnaoIgnoraAPenalidadeDeArmaduraPesada() {
        for (Raca raca : Racas.todas()) {
            assertEquals(raca == Racas.ANAO_DA_COLINA, raca.semPenalidadeDeArmaduraPesada(), raca.nome());
        }
    }

    @Test
    void srdTemDozeArmadurasEUmEscudo() {
        assertEquals(13, Armaduras.todas().size());
        assertEquals(15, Armaduras.PLACAS.forcaMinima());
        assertEquals(13, Armaduras.COTA_DE_MALHA.forcaMinima());
    }

    @Test
    void codigoDesconhecidoNaoAchaNada() {
        assertTrue(Racas.porCodigo("orc-espacial").isEmpty());
        assertTrue(Classes.porCodigo("ninja").isEmpty());
    }
}
