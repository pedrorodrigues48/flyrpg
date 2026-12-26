package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.Atributo.CONSTITUICAO;
import static br.com.flyrpg.regras.dnd5e.Atributo.DESTREZA;
import static br.com.flyrpg.regras.dnd5e.Atributo.FORCA;
import static br.com.flyrpg.regras.dnd5e.Atributo.SABEDORIA;
import static br.com.flyrpg.regras.dnd5e.Pericia.ATLETISMO;
import static br.com.flyrpg.regras.dnd5e.Pericia.PERCEPCAO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.com.flyrpg.dados.FonteFixa;
import br.com.flyrpg.regras.dnd5e.srd.Classes;

class SubidaDeNivelTest {

    /** Subida que nunca rola dado: se rolar, o teste quebra (a FonteFixa vazia reclama). */
    private final SubidaDeNivel subida = new SubidaDeNivel(new FonteFixa());

    /** Thorin recém-criado: anão da colina, guerreiro (d10). FOR 15, DES 10, CON 16, INT 8, SAB 14, CAR 12. PV 14. */
    private DadosDaFicha thorin() {
        PersonagemCriado criado = new CriadorDePersonagem().criar(new PedidoDeCriacao(
                "Thorin", "anao-da-colina", "guerreiro", "acolito",
                MetodoDeAtributos.VALORES_PADRAO, new Atributos(15, 10, 14, 8, 13, 12), List.of(),
                Set.of(ATLETISMO, PERCEPCAO), Set.of(), Set.of()));
        return DadosDaFicha.de(criado);
    }

    /** Thorin num nível qualquer, com o PV base de quem sempre pegou a média (10 + 6 por nível). */
    private DadosDaFicha thorinNoNivel(int nivel) {
        DadosDaFicha thorin = thorin();
        return noNivel(thorin, nivel, thorin.atributos(), 10 + 6 * (nivel - 1));
    }

    private static DadosDaFicha noNivel(DadosDaFicha dados, int nivel, Atributos atributos, int pvBase) {
        return dados.com(List.of(new NivelDeClasse(dados.classe(), nivel)), atributos, dados.pericias(), pvBase);
    }

    @Nested
    class PontosDeVida {

        @Test
        void pelaMediaGanhaMetadeDoDadoMaisUmMaisCon() {
            ResultadoDaSubida resultado = subida.subir(thorin(), PedidoDeSubida.pelaMedia());

            assertEquals(2, resultado.nivel());
            assertEquals(6, resultado.pvDoDado());          // d10: 10/2 + 1
            assertEquals(14, resultado.pvMaximoAntes());
            assertEquals(24, resultado.pvMaximoDepois());   // 14 + 6 + CON 3 + anão 1
            assertEquals(10, resultado.pvGanhos());
            assertEquals(16, resultado.dados().pvBase());   // 10 + 6
        }

        @Test
        void rolandoUsaODadoDeVida() {
            SubidaDeNivel rolando = new SubidaDeNivel(new FonteFixa(8));

            ResultadoDaSubida resultado = rolando.subir(thorin(), PedidoDeSubida.rolando());

            assertEquals(8, resultado.pvDoDado());
            assertEquals(26, resultado.pvMaximoDepois());   // 14 + 8 + 3 + 1
        }

        @Test
        void rolarUmAindaSomaACon() {
            SubidaDeNivel azarado = new SubidaDeNivel(new FonteFixa(1));

            ResultadoDaSubida resultado = azarado.subir(thorin(), PedidoDeSubida.rolando());

            assertEquals(1, resultado.pvDoDado());
            assertEquals(5, resultado.pvGanhos());          // 1 + 3 + 1
        }

        @Test
        void dadoForaDoDadoDeVidaEhErroDaFonte() {
            SubidaDeNivel quebrado = new SubidaDeNivel(new FonteFixa(11));

            assertThrows(IllegalStateException.class, () -> quebrado.subir(thorin(), PedidoDeSubida.rolando()));
        }

        @Test
        void mediaDeCadaDadoDeVida() {
            assertEquals(4, MetodoDePv.mediaDo(6));
            assertEquals(5, MetodoDePv.mediaDo(8));
            assertEquals(6, MetodoDePv.mediaDo(10));
            assertEquals(7, MetodoDePv.mediaDo(12));
        }

        @Test
        void aumentarConAgoraDaPvRetroativoEmTodosOsNiveis() {
            DadosDaFicha nivel3 = thorinNoNivel(3);         // PV base 22, PV 22 + 4×3 = 34

            ResultadoDaSubida resultado = subida.subir(nivel3,
                    PedidoDeSubida.pelaMedia().com(AumentoDeAtributo.doisEm(CONSTITUICAO)));

            assertEquals(34, resultado.pvMaximoAntes());
            assertEquals(18, resultado.dados().atributos().constituicao());
            assertEquals(48, resultado.pvMaximoDepois());   // PV base 28 + (CON 4 + anão 1) × 4
        }
    }

    @Nested
    class BonusDeProficiencia {

        @Test
        void sobeNoNivel5() {
            ResultadoDaSubida resultado = subida.subir(thorinNoNivel(4), PedidoDeSubida.pelaMedia());

            assertEquals(3, resultado.bonusDeProficiencia());
            assertTrue(resultado.proficienciaSubiu());
        }

        @Test
        void naoSobeDo1Pro2() {
            ResultadoDaSubida resultado = subida.subir(thorin(), PedidoDeSubida.pelaMedia());

            assertEquals(2, resultado.bonusDeProficiencia());
            assertFalse(resultado.proficienciaSubiu());
        }
    }

    @Nested
    class AumentoDeAtributoNaSubida {

        @Test
        void noNivel4ElePrecisaSerEscolhido() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> subida.subir(thorinNoNivel(3), PedidoDeSubida.pelaMedia()));

            assertEquals(List.of("No nível 4 a classe dá Aumento de Valor de Atributo: "
                    + "escolha +2 em um atributo, +1 em dois ou um talento"), erro.erros());
        }

        @Test
        void guerreiroTambemEscolheNo6() {
            ResultadoDaSubida resultado = subida.subir(thorinNoNivel(5),
                    PedidoDeSubida.pelaMedia().com(AumentoDeAtributo.umEmCada(FORCA, CONSTITUICAO)));

            assertEquals(16, resultado.dados().atributos().forca());
            assertEquals(17, resultado.dados().atributos().constituicao());
        }

        @Test
        void foraDoNivelCertoNaoPodeAumentar() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> subida.subir(thorin(), PedidoDeSubida.pelaMedia().com(AumentoDeAtributo.doisEm(FORCA))));

            assertEquals(List.of("O nível 2 não dá aumento de atributo nessa classe"), erro.erros());
        }

        @Test
        void magoNaoGanhaAumentoNo6() {
            DadosDaFicha mago = new DadosDaFicha(thorin().raca(), Classes.MAGO, 5, thorin().atributos(),
                    Set.of(), Set.of(), Classes.MAGO.salvaguardas(), 6 + 4 * 4, null, false);

            assertThrows(RegraVioladaException.class,
                    () -> subida.subir(mago, PedidoDeSubida.pelaMedia().com(AumentoDeAtributo.doisEm(FORCA))));
        }

        @Test
        void aumentoQuePassaDe20EhRecusado() {
            DadosDaFicha forte = thorinNoNivel(3);
            forte = noNivel(forte, 3, forte.atributos().com(FORCA, 19), forte.pvBase());
            DadosDaFicha antes = forte;

            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> subida.subir(antes, PedidoDeSubida.pelaMedia().com(AumentoDeAtributo.doisEm(FORCA))));

            assertEquals(List.of("FOR passaria de 20 (ficaria 21)"), erro.erros());
        }
    }

    @Nested
    class GanhosDaClasse {

        @Test
        void guerreiroNoNivel2GanhaSurtoDeAcao() {
            ResultadoDaSubida resultado = subida.subir(thorin(), PedidoDeSubida.pelaMedia());

            assertEquals(List.of("Surto de Ação (1 uso)"), resultado.ganhos());
        }

        @Test
        void oAumentoApareceNosGanhos() {
            ResultadoDaSubida resultado = subida.subir(thorinNoNivel(3),
                    PedidoDeSubida.pelaMedia().com(AumentoDeAtributo.doisEm(FORCA)));

            assertEquals(List.of(ProgressaoDeClasse.AUMENTO), resultado.ganhos());
        }
    }

    @Nested
    class Conferencias {

        @Test
        void nivel20NaoSobeMais() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> subida.subir(thorinNoNivel(20), PedidoDeSubida.pelaMedia()));

            assertEquals(List.of("Já está no nível máximo (20)"), erro.erros());
        }

        @Test
        void juntaTodosOsErrosDeUmaVez() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> subida.subir(thorinNoNivel(3), new PedidoDeSubida(null, null)));

            assertEquals(2, erro.erros().size(), erro.erros().toString());
        }

        @Test
        void subirNaoMudaOPersonagemDeAntes() {
            DadosDaFicha antes = thorin();

            subida.subir(antes, PedidoDeSubida.pelaMedia());

            assertEquals(1, antes.nivel());
            assertEquals(10, antes.pvBase());
        }

        @Test
        void sobeDo1Ao20PelaMedia() {
            // Os 7 aumentos do guerreiro, nível por nível
            Map<Integer, AumentoDeAtributo> aumentos = Map.of(
                    4, AumentoDeAtributo.umEmCada(FORCA, CONSTITUICAO),   // FOR 16, CON 17
                    6, AumentoDeAtributo.umEmCada(FORCA, CONSTITUICAO),   // FOR 17, CON 18
                    8, AumentoDeAtributo.umEmCada(FORCA, CONSTITUICAO),   // FOR 18, CON 19
                    12, AumentoDeAtributo.umEmCada(FORCA, CONSTITUICAO),  // FOR 19, CON 20
                    14, AumentoDeAtributo.umEmCada(FORCA, SABEDORIA),     // FOR 20, SAB 15
                    16, AumentoDeAtributo.doisEm(SABEDORIA),              // SAB 17
                    19, AumentoDeAtributo.umEmCada(SABEDORIA, DESTREZA)); // SAB 18, DES 11

            DadosDaFicha atual = thorin();
            for (int nivel = 2; nivel <= 20; nivel++) {
                atual = subida.subir(atual, PedidoDeSubida.pelaMedia().com(aumentos.get(nivel))).dados();
            }

            assertEquals(20, atual.nivel());
            assertEquals(new Atributos(20, 11, 20, 8, 18, 12), atual.atributos());
            assertEquals(10 + 6 * 19, atual.pvBase());
            assertEquals(244, new CalculadoraDeFicha().calcular(atual).pvMaximo()); // 124 + (CON 5 + anão 1) × 20
        }
    }
}
