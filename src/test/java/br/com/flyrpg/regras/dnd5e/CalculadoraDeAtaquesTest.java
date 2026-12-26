package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.regras.dnd5e.Ataque.Forma;
import br.com.flyrpg.regras.dnd5e.Ataque.Jeito;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques.ArmaCarregada;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import br.com.flyrpg.regras.dnd5e.srd.Treinos;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CalculadoraDeAtaquesTest {

    /** FOR 16 (+3) e DES 14 (+2). */
    private static final Atributos FORTE = new Atributos(16, 14, 14, 10, 10, 10);
    /** FOR 8 (-1) e DES 16 (+3). */
    private static final Atributos AGIL = new Atributos(8, 16, 12, 10, 14, 10);

    private final CalculadoraDeAtaques calculadora = new CalculadoraDeAtaques();

    private static DadosDaFicha ficha(Raca raca, Classe classe, int nivel, Atributos atributos, boolean escudo) {
        return new DadosDaFicha(raca, classe, nivel, atributos, Set.of(), Set.of(), classe.salvaguardas(),
                nivel * 5, null, escudo);
    }

    private static ArmaCarregada arma(String codigo) {
        Item item = SrdDeTeste.regra("armas", codigo, Item.class);
        return new ArmaCarregada(codigo, item.nome(), item.arma(), 0, 0);
    }

    private Ataque ataque(DadosDaFicha ficha, ArmaCarregada arma) {
        return calculadora.calcular(ficha, Treinos.de(ficha.classe(), ficha.raca()), List.of(arma)).getFirst();
    }

    private Forma primeira(DadosDaFicha ficha, String arma) {
        return ataque(ficha, arma(arma)).formas().getFirst();
    }

    private static final DadosDaFicha GUERREIRO = ficha(Racas.HUMANO, Classes.GUERREIRO, 1, FORTE, false);
    private static final DadosDaFicha LADINO = ficha(Racas.HUMANO, Classes.LADINO, 1, AGIL, false);

    @Nested
    class BonusEDano {

        @Test
        void corpoACorpoUsaForcaMaisProficiencia() {
            Forma espada = primeira(GUERREIRO, "espada-longa");
            assertThat(espada.bonus()).isEqualTo(5);
            assertThat(espada.dano()).isEqualTo("1d8+3");
            assertThat(espada.danoCritico()).isEqualTo("2d8+3");
            assertThat(espada.alcance()).isEqualTo(5);
        }

        @Test
        void aDistanciaUsaDestreza() {
            Forma arco = primeira(GUERREIRO, "arco-longo");
            assertThat(arco.jeito()).isEqualTo(Jeito.DISPARO);
            assertThat(arco.atributo()).isEqualTo(Atributo.DESTREZA);
            assertThat(arco.dano()).isEqualTo("1d8+2");
            assertThat(arco.alcance()).isEqualTo(150);
        }

        @Test
        void acuidadeUsaOMelhorDosDois() {
            assertThat(primeira(LADINO, "rapieira").atributo()).isEqualTo(Atributo.DESTREZA);
            assertThat(primeira(GUERREIRO, "rapieira").atributo()).isEqualTo(Atributo.FORCA);
        }

        @Test
        void semProficienciaSoOModificadorEUmAviso() {
            Ataque machado = ataque(LADINO, arma("machado-grande"));
            assertThat(machado.proficiente()).isFalse();
            assertThat(machado.formas().getFirst().bonus()).isEqualTo(-1);
            assertThat(machado.avisos()).hasSize(1);
        }

        @Test
        void aProficienciaDaRacaTambemConta() {
            DadosDaFicha maga = ficha(Racas.ALTO_ELFO, Classes.MAGO, 1, AGIL, false);
            assertThat(ataque(maga, arma("arco-longo")).proficiente()).isTrue();
            assertThat(ataque(maga, arma("alabarda")).proficiente()).isFalse();
        }

        @Test
        void versatilGanhaOJeitoDeDuasMaosMenosComEscudo() {
            assertThat(ataque(GUERREIRO, arma("espada-longa")).forma(Jeito.DUAS_MAOS).orElseThrow().dano()).isEqualTo("1d10+3");
            DadosDaFicha comEscudo = ficha(Racas.HUMANO, Classes.GUERREIRO, 1, FORTE, true);
            assertThat(ataque(comEscudo, arma("espada-longa")).forma(Jeito.DUAS_MAOS)).isEmpty();
            assertThat(ataque(comEscudo, arma("espada-grande")).avisos()).hasSize(1);
        }

        @Test
        void armaDeAlcanceVaiATresMetros() {
            assertThat(primeira(GUERREIRO, "alabarda").alcance()).isEqualTo(10);
        }

        @Test
        void aLancaArremessadaContinuaComForcaEOAlcanceDela() {
            Forma arremesso = ataque(GUERREIRO, arma("lanca")).forma(Jeito.ARREMESSO).orElseThrow();
            assertThat(arremesso.atributo()).isEqualTo(Atributo.FORCA);
            assertThat(arremesso.alcance()).isEqualTo(20);
            assertThat(arremesso.alcanceLongo()).isEqualTo(60);
        }

        @Test
        void aRedeAcertaMasNaoCausaDano() {
            Forma rede = primeira(GUERREIRO, "rede");
            assertThat(rede.bonus()).isEqualTo(4);
            assertThat(rede.dano()).isNull();
        }

        @Test
        void oBonusDaPropriaArmaSomaNoAtaqueENoDano() {
            Item espada = SrdDeTeste.regra("armas", "espada-longa", Item.class);
            Forma magica = ataque(GUERREIRO, new ArmaCarregada("espada-longa", "Fio do Sal", espada.arma(), 1, 2)).formas().getFirst();
            assertThat(magica.bonus()).isEqualTo(6);
            assertThat(magica.dano()).isEqualTo("1d8+5");
        }
    }

    @Nested
    class SegundaMao {

        @Test
        void soArmaLeveESemOModificadorNoDano() {
            Ataque adaga = ataque(LADINO, arma("adaga"));
            assertThat(adaga.segundaMao()).isTrue();
            assertThat(adaga.formas().getFirst().danoSegundaMao()).isEqualTo("1d4");
            assertThat(adaga.formas().getFirst().danoCriticoSegundaMao()).isEqualTo("2d4");
            assertThat(ataque(LADINO, arma("rapieira")).formas().getFirst().danoSegundaMao()).isNull();
        }

        @Test
        void oModificadorNegativoContinuaTirando() {
            DadosDaFicha fraco = ficha(Racas.HUMANO, Classes.GUERREIRO, 1, new Atributos(8, 8, 10, 10, 10, 10), false);
            assertThat(primeira(fraco, "machadinha").danoSegundaMao()).isEqualTo("1d6-1");
        }
    }

    @Nested
    class ClassesERacas {

        @Test
        void oGolpeDesarmadoCausaUmMaisForca() {
            Ataque golpe = calculadora.calcular(GUERREIRO, TreinoComArmas.NENHUM, List.of()).getFirst();
            assertThat(golpe.codigo()).isEqualTo("desarmado");
            assertThat(golpe.formas().getFirst().bonus()).isEqualTo(5);
            assertThat(golpe.formas().getFirst().dano()).isEqualTo("4");
        }

        @Test
        void oMongeUsaDestrezaEODadoDasArtesMarciais() {
            DadosDaFicha monge = ficha(Racas.HUMANO, Classes.MONGE, 11, AGIL, false);
            assertThat(primeira(monge, "bordao").dano()).isEqualTo("1d8+3");
            assertThat(primeira(monge, "bordao").bonus()).isEqualTo(7);
            assertThat(calculadora.calcular(monge, TreinoComArmas.NENHUM, List.of()).getFirst().formas().getFirst().dano())
                    .isEqualTo("1d8+3");
            // Com escudo, as artes marciais param
            DadosDaFicha comEscudo = ficha(Racas.HUMANO, Classes.MONGE, 11, AGIL, true);
            assertThat(primeira(comEscudo, "bordao").dano()).isEqualTo("1d6-1");
        }

        @Test
        void oDadoDoMongeEOsAtaquesExtrasSaoOsDaFonte() {
            var niveis = SrdDeTeste.fonte("Levels");
            for (int nivel = 1; nivel <= 20; nivel++) {
                assertThat(CalculadoraDeAtaques.dadoDeMonge(nivel)).isEqualTo("1d"
                        + niveis.get("monk-" + nivel).at("/class_specific/martial_arts/dice_value").asInt());
                assertThat(calculadora.ataquesPorAcao(ficha(Racas.HUMANO, Classes.GUERREIRO, nivel, FORTE, false)))
                        .isEqualTo(1 + niveis.get("fighter-" + nivel).at("/class_specific/extra_attacks").asInt());
                int brutal = niveis.get("barbarian-" + nivel).at("/class_specific/brutal_critical_dice").asInt();
                assertThat(primeira(ficha(Racas.HUMANO, Classes.BARBARO, nivel, FORTE, false), "machado-grande").danoCritico())
                        .isEqualTo((2 + brutal) + "d12+3");
            }
            assertThat(calculadora.ataquesPorAcao(ficha(Racas.HUMANO, Classes.MAGO, 20, FORTE, false))).isEqualTo(1);
            assertThat(calculadora.ataquesPorAcao(ficha(Racas.HUMANO, Classes.PALADINO, 5, FORTE, false))).isEqualTo(2);
        }

        @Test
        void oMeioOrcGanhaUmDadoNoCriticoCorpoACorpo() {
            DadosDaFicha orc = ficha(Racas.MEIO_ORC, Classes.GUERREIRO, 1, FORTE, false);
            assertThat(primeira(orc, "machado-grande").danoCritico()).isEqualTo("3d12+3");
            assertThat(primeira(orc, "arco-longo").danoCritico()).isEqualTo("2d8+2");
        }

        @Test
        void pequenoComArmaPesadaTemDesvantagem() {
            DadosDaFicha halfling = ficha(Racas.HALFLING_PES_LEVES, Classes.GUERREIRO, 1, FORTE, false);
            assertThat(ataque(halfling, arma("espada-grande")).desvantagem()).isTrue();
            assertThat(ataque(halfling, arma("espada-curta")).desvantagem()).isFalse();
        }
    }

    @Nested
    class ArmaInventada {

        @Test
        void recusaOQueNaoFazSentido() {
            assertThatThrownBy(() -> new Arma(CategoriaDeArma.SIMPLES, false, "1d6", null, null, Set.of(), null, null, null))
                    .hasMessageContaining("tipo");
            assertThatThrownBy(() -> new Arma(CategoriaDeArma.SIMPLES, true, "1d6", null, TipoDeDano.FOGO, Set.of(), null, null, null))
                    .hasMessageContaining("alcance");
            assertThatThrownBy(() -> new Arma(CategoriaDeArma.SIMPLES, false, "1d6", null, TipoDeDano.FOGO,
                    Set.of(PropriedadeDeArma.VERSATIL), null, null, null)).hasMessageContaining("duas mãos");
            assertThatThrownBy(() -> new Arma(CategoriaDeArma.SIMPLES, true, "1d6", null, TipoDeDano.FOGO, Set.of(), 60, 30, null))
                    .hasMessageContaining("alcance longo");
        }
    }
}
