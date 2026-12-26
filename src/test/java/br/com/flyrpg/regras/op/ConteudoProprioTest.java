package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ConteudoProprioTest {

    private static ArmaDoAgente arma(String dano, int margem) {
        return new ArmaDoAgente("", "Gancho", 0, dano, null, margem, 2, null, "Corte", 1, ArmaDoAgente.Empunhadura.LEVE,
                Proficiencia.ARMAS_SIMPLES, ArmaDoAgente.Uso.CORPO_A_CORPO, false, false, null);
    }

    private static Ameaca ameaca(Ameaca.DefesaDaAmeaca... defesas) {
        return new Ameaca("", "Sombra", 20, Ameaca.Tamanho.MEDIO, Ameaca.Tipo.CRIATURA, Elemento.MORTE, 14, 30, 9,
                new Atributos(2, 1, 0, 1, 2), Map.of(Pericia.INICIATIVA, 5), List.of(defesas), null, List.of(), "");
    }

    @Test
    void oDanoDaArmaESoDeDados() {
        assertThat(ConteudoProprio.erros(arma("2d6", 19))).isEmpty();
        for (String errado : new String[] {"2d6+3", "d8", "0d6", "13d6", "1d7", "muito"}) {
            assertThat(ConteudoProprio.erros(arma(errado, 19))).as(errado)
                    .containsExactly("O dano da arma é só de dados, como 1d8 ou 2d6");
        }
        assertThat(ConteudoProprio.erros(arma("1d6", 21))).containsExactly("A margem de ameaça vai de 2 a 20");
    }

    @Test
    void osEfeitosSaoSoOsDaLista() {
        assertThat(erros(new Efeito(Efeito.Tipo.PV, 1, Efeito.Cada.POR_NEX, null))).isEmpty();
        assertThat(erros(new Efeito(Efeito.Tipo.PERICIA, 2, null, "LUTA"))).isEmpty();
        assertThat(erros(new Efeito(Efeito.Tipo.PERICIA, 2, null, "VOAR"))).containsExactly("Escolha a perícia do efeito");
        assertThat(erros(new Efeito(Efeito.Tipo.PROFICIENCIA, 0, null, null)))
                .containsExactly("Escolha o que o efeito ensina a usar");
        assertThat(erros(new Efeito(Efeito.Tipo.SANIDADE_PELA_METADE, 0, null, null)))
                .containsExactly("Um dos efeitos não existe para conteúdo próprio");
        assertThat(erros(new Efeito(Efeito.Tipo.DEFESA, 500, null, null)))
                .containsExactly("O valor de cada efeito vai de -50 a 50");
    }

    private static List<String> erros(Efeito efeito) {
        return ConteudoProprio.erros(new ItemDoAgente("", "Capa", ItemDoAgente.Tipo.ACESSORIO, 0, 1, "", List.of(efeito)));
    }

    @Test
    void aTrilhaSoDaHabilidadeNosNexDela() {
        assertThat(ConteudoProprio.erros(trilha(10, 40))).isEmpty();
        assertThat(ConteudoProprio.erros(trilha(10, 10))).containsExactly("Só cabe uma habilidade em cada NEX");
        assertThat(ConteudoProprio.erros(trilha(15))).containsExactly("A trilha dá habilidade nos NEX 10%, 40%, 65% e 99%");
        assertThat(ConteudoProprio.erros(trilha())).containsExactly("A trilha precisa de pelo menos uma habilidade");
    }

    private static Trilha trilha(int... nex) {
        return new Trilha("", "Vigia", Classe.ESPECIALISTA, "", java.util.Arrays.stream(nex)
                .mapToObj(n -> new Trilha.HabilidadeDeTrilha(n, "Ronda", null, "", null)).toList());
    }

    @Test
    void oPoderSoGuardaDeQuemServeParaOTipo() {
        Poder misturado = new Poder("", "Casca", Poder.Tipo.PARANORMAL, List.of("COMBATENTE", "SANGUE"), null, null, "", null);
        assertThat(ConteudoProprio.arrumar(misturado).de()).containsExactly("SANGUE");
    }

    @Test
    void aAmeacaResisteETemeCadaDano() {
        Ameaca sombra = ameaca(
                new Ameaca.DefesaDaAmeaca(Ameaca.DefesaDaAmeaca.Classe.RESISTENTE, Set.of(DanoDoOp.CORTE, DanoDoOp.MORTE), 5),
                new Ameaca.DefesaDaAmeaca(Ameaca.DefesaDaAmeaca.Classe.RESISTENTE, Set.of(DanoDoOp.MORTE), 10),
                new Ameaca.DefesaDaAmeaca(Ameaca.DefesaDaAmeaca.Classe.IMUNE, Set.of(DanoDoOp.FRIO), 0));

        assertThat(ConteudoProprio.erros(sombra)).isEmpty();
        assertThat(sombra.danoQuePassa(12, DanoDoOp.CORTE)).isEqualTo(7);
        assertThat(sombra.danoQuePassa(12, DanoDoOp.MORTE)).as("vale a maior, não a soma").isEqualTo(2);
        assertThat(sombra.danoQuePassa(12, DanoDoOp.FRIO)).isZero();
        assertThat(sombra.danoQuePassa(3, DanoDoOp.CORTE)).isZero();
        assertThat(sombra.danoQuePassa(12, DanoDoOp.FOGO)).isEqualTo(12);
        assertThat(sombra.danoQuePassa(12, null)).isEqualTo(12);
    }

    @Test
    void oTesteDaAmeacaUsaOAtributoDaPericia() {
        assertThat(ameaca().teste(Pericia.INICIATIVA).expressao()).isEqualTo("2d20+5");
        assertThat(ameaca().teste(Pericia.INVESTIGACAO)).isEqualTo(new Teste(2, true, 0));
    }
}
