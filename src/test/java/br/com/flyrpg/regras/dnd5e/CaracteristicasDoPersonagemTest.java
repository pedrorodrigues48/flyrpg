package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques.ArmaCarregada;
import br.com.flyrpg.regras.dnd5e.Caracteristica.QuandoDoExtra;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Contador;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Estado;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Origem;
import br.com.flyrpg.regras.dnd5e.Efeito.DescansoQueDevolve;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import br.com.flyrpg.regras.dnd5e.srd.Treinos;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CaracteristicasDoPersonagemTest {

    /** FOR 16 (+3), DES 14 (+2), CON 14 (+2), INT 10, SAB 12 (+1), CAR 16 (+3). */
    private static final Atributos ATRIBUTOS = new Atributos(16, 14, 14, 10, 12, 16);

    private static CaracteristicasDoPersonagem de(String classe, int nivel, String subclasse, boolean naConta) {
        List<Origem> origens = new ArrayList<>();
        GuiaDaClasse guia = SrdDeTeste.guias().get(classe);
        origens.add(new Origem(classe, guia.nome(), classe, nivel, true, guia.caracteristicas()));
        if (subclasse != null) {
            Subclasse s = SrdDeTeste.regra("subclasses", subclasse, Subclasse.class);
            origens.add(new Origem(s.codigo(), s.nome(), classe, nivel, false, s.caracteristicas()));
        }
        return new CaracteristicasDoPersonagem(origens, Estado.NOVO, naConta);
    }

    private static CaracteristicasDoPersonagem de(String classe, int nivel, String subclasse) {
        return de(classe, nivel, subclasse, true);
    }

    private static CaracteristicasDoPersonagem escolher(CaracteristicasDoPersonagem quem, String chave, String... opcoes) {
        Map<String, Magia> magias = Stream.of(opcoes).flatMap(o -> SrdDeTeste.magia(o).stream())
                .collect(Collectors.toMap(Magia::codigo, Function.identity()));
        return quem.escolher(chave, List.of(opcoes), Set.of(Pericia.ATLETISMO, Pericia.PERCEPCAO), magias, 5);
    }

    private static DadosDaFicha dados(String classe, int nivel, Armadura armadura, boolean escudo,
                                      CaracteristicasDoPersonagem caracteristicas) {
        Classe c = Classes.porCodigo(classe).orElseThrow();
        return new DadosDaFicha(Racas.HUMANO, c, nivel, ATRIBUTOS, Set.of(Pericia.ATLETISMO, Pericia.PERCEPCAO), Set.of(),
                c.salvaguardas(), nivel * 5, armadura, escudo).com(caracteristicas);
    }

    private static Ficha ficha(DadosDaFicha dados) {
        return new CalculadoraDeFicha().calcular(dados);
    }

    private static Ataque.Forma ataque(DadosDaFicha dados, String arma) {
        return ataqueCom(dados, arma).formas().getFirst();
    }

    private static Ataque ataqueCom(DadosDaFicha dados, String arma) {
        Item item = SrdDeTeste.regra("armas", arma, Item.class);
        return new CalculadoraDeAtaques().calcular(dados, Treinos.de(dados.classe(), dados.raca()),
                List.of(new ArmaCarregada(arma, item.nome(), item.arma(), 0, 0))).getFirst();
    }

    private static Armadura armadura(String codigo) {
        return SrdDeTeste.regra("equipamentos", codigo, Item.class).comoArmadura();
    }

    private static Contador contador(CaracteristicasDoPersonagem quem, String chave) {
        return quem.contadores(ATRIBUTOS).stream().filter(c -> c.chave().equals(chave)).findFirst().orElseThrow();
    }

    @Nested
    class Ganhar {

        @Test
        void soAsDosNiveisQueJaTem() {
            assertThat(de("barbaro", 2, null).ganhas()).extracting(g -> g.caracteristica().codigo())
                    .contains("furia", "ataque-descuidado").doesNotContain("ataque-extra");
        }

        @Test
        void aQueExigeUmaOpcaoSoAparecePraQuemEscolheu() {
            CaracteristicasDoPersonagem bruxo = de("bruxo", 3, null);
            assertThat(bruxo.ganhas()).noneMatch(g -> g.caracteristica().codigo().equals("truques-do-livro-das-sombras"));
            assertThat(escolher(bruxo, "bruxo/dadiva-do-pacto", "pacto-do-tomo").ganhas())
                    .anyMatch(g -> g.caracteristica().codigo().equals("truques-do-livro-das-sombras"));
        }
    }

    @Nested
    class NaFicha {

        @Test
        void movimentoRapidoSoSemArmaduraPesada() {
            CaracteristicasDoPersonagem barbaro = de("barbaro", 5, null);
            assertThat(ficha(dados("barbaro", 5, null, false, barbaro)).deslocamento()).isEqualTo(40);
            assertThat(ficha(dados("barbaro", 5, armadura("cota-de-malha"), false, barbaro)).deslocamento()).isEqualTo(30);
        }

        @Test
        void personagemAntigoSoMudaDepoisDeAceitar() {
            CaracteristicasDoPersonagem antigo = de("barbaro", 5, null, false);
            assertThat(ficha(dados("barbaro", 5, null, false, antigo)))
                    .isEqualTo(ficha(dados("barbaro", 5, null, false, CaracteristicasDoPersonagem.NENHUMA)));
            assertThat(antigo.foraDaConta()).containsExactly("Movimento Rápido");
            assertThat(de("barbaro", 5, null).foraDaConta()).isEmpty();
        }

        @Test
        void oEstiloDeLutaDefesaSoContaComArmadura() {
            CaracteristicasDoPersonagem guerreiro = escolher(de("guerreiro", 1, null), "guerreiro/estilo-de-luta", "defesa");
            assertThat(ficha(dados("guerreiro", 1, null, false, guerreiro)).classeDeArmadura()).isEqualTo(12);
            assertThat(ficha(dados("guerreiro", 1, armadura("cota-de-malha"), false, guerreiro)).classeDeArmadura()).isEqualTo(17);
        }

        @Test
        void aEspecializacaoDobraAProficiencia() {
            CaracteristicasDoPersonagem ladino = escolher(de("ladino", 1, null), "ladino/especializacao", "PERCEPCAO");
            assertThat(ficha(dados("ladino", 1, null, false, ladino)).pericias().get(Pericia.PERCEPCAO))
                    .isEqualTo(new Ficha.Bonus(5, true, true));
        }

        @Test
        void pauParaTodaObraSomaMetadeOndeNaoTemProficiencia() {
            Ficha bardo = ficha(dados("bardo", 5, null, false, de("bardo", 5, null)));
            assertThat(bardo.pericia(Pericia.FURTIVIDADE)).isEqualTo(3); // +2 de DES, +1 (metade de 3)
            assertThat(bardo.pericia(Pericia.PERCEPCAO)).isEqualTo(4);   // +1 de SAB, +3: já tem proficiência
            assertThat(bardo.iniciativa()).isEqualTo(3);
            assertThat(bardo.atributos().get(Atributo.FORCA)).isEqualTo(new Ficha.ValorDeAtributo(16, 3, 4));
            assertThat(bardo.salvaguarda(Atributo.FORCA)).isEqualTo(3); // salvaguarda não é teste
        }

        @Test
        void atletaNotavelArredondaParaCimaESoNosAtributosFisicos() {
            Ficha campeao = ficha(dados("guerreiro", 7, null, false, de("guerreiro", 7, "campeao")));
            assertThat(campeao.pericia(Pericia.ACROBACIA)).isEqualTo(4); // +2 de DES, +2 (metade de 3, para cima)
            assertThat(campeao.pericia(Pericia.ARCANISMO)).isZero();
        }

        @Test
        void aAuraDeProtecaoSomaCarismaEmTodasAsSalvaguardas() {
            Ficha paladino = ficha(dados("paladino", 6, null, false, de("paladino", 6, null)));
            assertThat(paladino.salvaguarda(Atributo.FORCA)).isEqualTo(6);
            assertThat(paladino.salvaguarda(Atributo.CARISMA)).isEqualTo(9);
        }

        @Test
        void almaDeDiamanteDaProficienciaEmTodasAsSalvaguardas() {
            assertThat(ficha(dados("monge", 14, null, false, de("monge", 14, null))).salvaguardas().values())
                    .allMatch(Ficha.Bonus::proficiente);
        }

        @Test
        void campeaoPrimitivoPassaDe20MasNaoDe24() {
            Ficha barbaro = ficha(dados("barbaro", 20, null, false, de("barbaro", 20, null)));
            assertThat(barbaro.atributos().get(Atributo.FORCA).valor()).isEqualTo(20);
            DadosDaFicha forte = new DadosDaFicha(Racas.HUMANO, Classes.BARBARO, 20, new Atributos(22, 10, 20, 10, 10, 10),
                    Set.of(), Set.of(), Set.of(), 100, null, false).com(de("barbaro", 20, null));
            assertThat(ficha(forte).atributos().get(Atributo.FORCA).valor()).isEqualTo(24);
            assertThat(ficha(forte).atributos().get(Atributo.CONSTITUICAO).valor()).isEqualTo(24);
        }

        @Test
        void resistenciaDraconicaDaPvPorNivelECa13MaisDestreza() {
            Ficha com = ficha(dados("feiticeiro", 4, null, false, de("feiticeiro", 4, "linhagem-draconica")));
            Ficha sem = ficha(dados("feiticeiro", 4, null, false, de("feiticeiro", 4, null)));
            assertThat(com.pvMaximo() - sem.pvMaximo()).isEqualTo(4);
            assertThat(com.classeDeArmadura()).isEqualTo(15);
        }

        @Test
        void asPericiasDoColegioDoConhecimentoEntram() {
            CaracteristicasDoPersonagem bardo = escolher(de("bardo", 3, "colegio-do-conhecimento"),
                    "colegio-do-conhecimento/proficiencias-adicionais", "ARCANISMO", "HISTORIA");
            assertThat(ficha(dados("bardo", 3, null, false, bardo)).pericias().get(Pericia.ARCANISMO).proficiente()).isTrue();
            assertThat(bardo.ganha("colegio-do-conhecimento/proficiencias-adicionais").faltam()).isEqualTo(1);
        }
    }

    @Nested
    class NoAtaque {

        @Test
        void aFuriaSomaNoDanoCorpoACorpoComForcaEDaResistenciaSoEnquantoDura() {
            CaracteristicasDoPersonagem calmo = de("barbaro", 1, null);
            CaracteristicasDoPersonagem furioso = calmo.usar("barbaro/furia", 1, ATRIBUTOS);
            assertThat(ataque(dados("barbaro", 1, null, false, calmo), "machado-grande").dano()).isEqualTo("1d12+3");
            DadosDaFicha emFuria = dados("barbaro", 1, null, false, furioso);
            assertThat(ataque(emFuria, "machado-grande").dano()).isEqualTo("1d12+5");
            assertThat(ataque(emFuria, "arco-curto").dano()).isEqualTo("1d6+2");
            assertThat(ficha(emFuria).resistencias())
                    .containsExactlyInAnyOrder(TipoDeDano.CONCUSSAO, TipoDeDano.CORTANTE, TipoDeDano.PERFURANTE);
            assertThat(ficha(dados("barbaro", 1, null, false, furioso.encerrar("barbaro/furia"))).resistencias()).isEmpty();
            assertThat(ficha(dados("barbaro", 1, armadura("cota-de-malha"), false, furioso)).resistencias()).isEmpty();
        }

        @Test
        void oDesarmadoTambemGanhaODanoDaFuria() {
            DadosDaFicha emFuria = dados("barbaro", 1, null, false, de("barbaro", 1, null).usar("barbaro/furia", 1, ATRIBUTOS));
            assertThat(new CalculadoraDeAtaques().calcular(emFuria, Treinos.de(Classes.BARBARO, Racas.HUMANO), List.of())
                    .getFirst().formas().getFirst().dano()).isEqualTo("6");
        }

        @Test
        void arqueariaDuelosEDuasArmas() {
            Function<String, DadosDaFicha> com = estilo -> dados("guerreiro", 1, null, false,
                    escolher(de("guerreiro", 1, null), "guerreiro/estilo-de-luta", estilo));
            assertThat(ataque(com.apply("arquearia"), "arco-longo").bonus()).isEqualTo(6);
            assertThat(ataque(com.apply("arquearia"), "espada-longa").bonus()).isEqualTo(5);
            Ataque espada = ataqueCom(com.apply("duelo"), "espada-longa");
            assertThat(espada.forma(Ataque.Jeito.CORPO_A_CORPO).orElseThrow().dano()).isEqualTo("1d8+5");
            assertThat(espada.forma(Ataque.Jeito.DUAS_MAOS).orElseThrow().dano()).isEqualTo("1d10+3");
            assertThat(ataque(com.apply("duelo"), "machado-grande").dano()).isEqualTo("1d12+3");
            assertThat(ataque(com.apply("duelo"), "espada-curta").danoSegundaMao()).isEqualTo("1d6");
            assertThat(ataque(com.apply("luta-com-duas-armas"), "espada-curta").danoSegundaMao()).isEqualTo("1d6+3");
        }

        @Test
        void oCampeaoFazCriticoCom19EDepoisCom18() {
            assertThat(ataqueCom(dados("guerreiro", 2, null, false, de("guerreiro", 2, "campeao")), "espada-longa").criticoEm()).isEqualTo(20);
            assertThat(ataqueCom(dados("guerreiro", 3, null, false, de("guerreiro", 3, "campeao")), "espada-longa").criticoEm()).isEqualTo(19);
            assertThat(ataqueCom(dados("guerreiro", 15, null, false, de("guerreiro", 15, "campeao")), "espada-longa").criticoEm()).isEqualTo(18);
        }

        @Test
        void oFurtivoSoServeComAcuidadeOuADistancia() {
            DadosDaFicha ladino = dados("ladino", 5, null, false, de("ladino", 5, null));
            assertThat(de("ladino", 5, null).danosExtras()).singleElement()
                    .satisfies(e -> assertThat(e.dados()).isEqualTo("3d6"));
            assertThat(serve(QuandoDoExtra.FURTIVO, ladino, "adaga")).isTrue();
            assertThat(serve(QuandoDoExtra.FURTIVO, ladino, "arco-curto")).isTrue();
            assertThat(serve(QuandoDoExtra.FURTIVO, ladino, "clava")).isFalse();
            assertThat(serve(QuandoDoExtra.CORPO_A_CORPO, ladino, "arco-curto")).isFalse();
        }

        private boolean serve(QuandoDoExtra quando, DadosDaFicha dados, String arma) {
            Ataque ataque = ataqueCom(dados, arma);
            return CalculadoraDeAtaques.serve(quando, ataque, ataque.formas().getFirst());
        }
    }

    @Nested
    class Usos {

        @Test
        void acabaEVoltaNoDescansoCerto() {
            CaracteristicasDoPersonagem guerreiro = de("guerreiro", 9, null)
                    .usar("guerreiro/surto-de-acao", 1, ATRIBUTOS).usar("guerreiro/indomavel", 1, ATRIBUTOS);
            assertThatThrownBy(() -> guerreiro.usar("guerreiro/surto-de-acao", 1, ATRIBUTOS))
                    .hasMessageContaining("Volta no descanso curto ou longo");
            CaracteristicasDoPersonagem aposCurto = guerreiro.aposDescanso(DescansoQueDevolve.CURTO);
            assertThat(contador(aposCurto, "guerreiro/surto-de-acao").restantes()).isEqualTo(1);
            assertThat(contador(aposCurto, "guerreiro/indomavel").restantes()).isZero();
            assertThat(contador(guerreiro.aposDescanso(DescansoQueDevolve.LONGO), "guerreiro/indomavel").restantes()).isEqualTo(1);
        }

        @Test
        void aInspiracaoDeBardoPassaAVoltarNoCurtoNo5() {
            for (int nivel : new int[] {4, 5}) {
                CaracteristicasDoPersonagem bardo = de("bardo", nivel, null).usar("bardo/inspiracao-de-bardo", 1, ATRIBUTOS)
                        .aposDescanso(DescansoQueDevolve.CURTO);
                assertThat(contador(bardo, "bardo/inspiracao-de-bardo").restantes()).isEqualTo(nivel == 5 ? 3 : 2);
            }
        }

        @Test
        void osPontosSeGastamVariosDeUmaVezEOsUsosNao() {
            CaracteristicasDoPersonagem paladino = de("paladino", 4, null).usar("paladino/cura-pelas-maos", 15, ATRIBUTOS);
            assertThat(contador(paladino, "paladino/cura-pelas-maos").restantes()).isEqualTo(5);
            assertThatThrownBy(() -> paladino.usar("paladino/cura-pelas-maos", 6, ATRIBUTOS)).hasMessageContaining("só restam 5");
            assertThatThrownBy(() -> paladino.usar("paladino/sentido-divino", 2, ATRIBUTOS)).hasMessageContaining("um uso por vez");
        }

        @Test
        void osUsosPeloAtributoTemMinimoDeUm() {
            Atributos timido = new Atributos(10, 10, 10, 10, 10, 6);
            assertThat(de("bardo", 1, null).contadores(timido).getFirst().total()).isEqualTo(1);
            assertThat(de("paladino", 1, null).contadores(timido).getFirst().total()).isZero(); // 1 + CAR (-2)
        }

        @Test
        void aFuriaDo20NaoTemLimite() {
            CaracteristicasDoPersonagem barbaro = de("barbaro", 20, null);
            for (int i = 0; i < 10; i++) {
                barbaro = barbaro.usar("barbaro/furia", 1, ATRIBUTOS).encerrar("barbaro/furia");
            }
            assertThat(contador(barbaro, "barbaro/furia").semLimite()).isTrue();
        }

        @Test
        void naoEntraEmFuriaDuasVezesEDescansarEncerra() {
            CaracteristicasDoPersonagem furioso = de("barbaro", 1, null).usar("barbaro/furia", 1, ATRIBUTOS);
            assertThatThrownBy(() -> furioso.usar("barbaro/furia", 1, ATRIBUTOS)).hasMessageContaining("já está ativa");
            assertThat(contador(furioso.aposDescanso(DescansoQueDevolve.CURTO), "barbaro/furia"))
                    .matches(c -> !c.ativa() && c.gastos() == 1);
        }

        @Test
        void devolverCorrigeUmCliqueErrado() {
            CaracteristicasDoPersonagem barbaro = de("barbaro", 1, null).usar("barbaro/furia", 1, ATRIBUTOS);
            assertThat(contador(barbaro.devolver("barbaro/furia", 1, ATRIBUTOS), "barbaro/furia").gastos()).isZero();
            assertThatThrownBy(() -> de("barbaro", 1, null).devolver("barbaro/furia", 1, ATRIBUTOS))
                    .isInstanceOf(RegraVioladaException.class);
        }
    }

    @Nested
    class Escolher {

        @Test
        void naoPassaDoLimiteNemAceitaOQueNaoExiste() {
            CaracteristicasDoPersonagem guerreiro = de("guerreiro", 1, null);
            assertThatThrownBy(() -> escolher(guerreiro, "guerreiro/estilo-de-luta", "defesa", "duelo"))
                    .hasMessageContaining("até 1");
            assertThatThrownBy(() -> escolher(guerreiro, "guerreiro/estilo-de-luta", "voar")).hasMessageContaining("não existe");
            assertThatThrownBy(() -> escolher(guerreiro, "mago/estilo", "defesa")).hasMessageContaining("não tem essa");
        }

        @Test
        void oCampeaoNaoRepeteOEstilo() {
            CaracteristicasDoPersonagem campeao = escolher(de("guerreiro", 10, "campeao"), "guerreiro/estilo-de-luta", "defesa");
            assertThatThrownBy(() -> escolher(campeao, "campeao/estilo-de-luta-adicional", "defesa"))
                    .hasMessageContaining("já foi escolhida");
        }

        @Test
        void aInvocacaoPedeNivelEPacto() {
            CaracteristicasDoPersonagem bruxo = de("bruxo", 5, null);
            assertThatThrownBy(() -> escolher(bruxo, "bruxo/invocacoes-misticas", "visao-da-bruxa")).hasMessageContaining("15º nível");
            assertThatThrownBy(() -> escolher(bruxo, "bruxo/invocacoes-misticas", "lamina-sedenta"))
                    .hasMessageContaining("pede Pacto da Lâmina");
            assertThat(escolher(escolher(bruxo, "bruxo/dadiva-do-pacto", "pacto-da-lamina"),
                    "bruxo/invocacoes-misticas", "lamina-sedenta").ganha("bruxo/invocacoes-misticas").escolhidas()).hasSize(1);
        }

        @Test
        void aEspecializacaoPedeProficienciaEAPericiaNovaNao() {
            assertThatThrownBy(() -> escolher(de("ladino", 1, null), "ladino/especializacao", "ARCANISMO"))
                    .hasMessageContaining("pede proficiência");
            assertThatThrownBy(() -> escolher(de("bardo", 3, "colegio-do-conhecimento"),
                    "colegio-do-conhecimento/proficiencias-adicionais", "PERCEPCAO")).hasMessageContaining("já tem proficiência");
        }

        @Test
        void umArcanoPorCirculoESoOsLiberados() {
            CaracteristicasDoPersonagem bruxo = de("bruxo", 13, null);
            assertThatThrownBy(() -> escolher(bruxo, "bruxo/arcano-mistico", "bola-de-fogo")).isInstanceOf(RegraVioladaException.class);
            CaracteristicasDoPersonagem comArcano = escolher(bruxo, "bruxo/arcano-mistico", "circulo-da-morte");
            assertThat(comArcano.magiasSemEspaco("bruxo")).containsExactly("circulo-da-morte");
            String chave = comArcano.contadorDaMagia("bruxo", "circulo-da-morte").orElseThrow();
            CaracteristicasDoPersonagem gasto = comArcano.usar(chave, 1, ATRIBUTOS);
            assertThatThrownBy(() -> gasto.usar(chave, 1, ATRIBUTOS)).hasMessageContaining("não sobrou nenhum uso");
        }
    }

    @Nested
    class DeMagia {

        @Test
        void oCirculoDaTerraPreparaAsMagiasDoTerrenoAteONivel() {
            CaracteristicasDoPersonagem druida = escolher(de("druida", 5, "circulo-da-terra"),
                    "circulo-da-terra/magias-de-circulo", "artico");
            assertThat(druida.magiasSempre("druida")).containsExactlyInAnyOrder("imobilizar-pessoa", "crescer-espinhos",
                    "tempestade-de-granizo", "lentidao");
            assertThat(druida.magiasSempre("mago")).isEmpty();
        }

        @Test
        void aInvocacaoAVontadeNaoGastaEspacoEADeUmUsoTemContador() {
            CaracteristicasDoPersonagem bruxo = escolher(de("bruxo", 5, null), "bruxo/invocacoes-misticas",
                    "armadura-das-sombras", "atolar-a-mente");
            assertThat(bruxo.magiasSemEspaco("bruxo")).containsExactly("armadura-arcana");
            assertThat(bruxo.magiasSempre("bruxo")).containsExactly("lentidao");
            assertThat(bruxo.contadorDaMagia("bruxo", "lentidao")).contains("bruxo/invocacoes-misticas/atolar-a-mente");
            assertThat(bruxo.contadorDaMagia("bruxo", "armadura-arcana")).isEmpty();
        }

        @Test
        void osSegredosMagicosOcupamLugarNoLimite() {
            CaracteristicasDoPersonagem bardo = escolher(de("bardo", 10, "colegio-do-conhecimento"),
                    "bardo/segredos-magicos", "bola-de-fogo", "misseis-magicos");
            assertThat(bardo.ocupadasNoLimite("bardo")).isEqualTo(2);
            assertThat(bardo.magiasSempre("bardo")).contains("bola-de-fogo");
            assertThat(escolher(bardo, "colegio-do-conhecimento/segredos-magicos-adicionais", "relampago")
                    .ocupadasNoLimite("bardo")).isEqualTo(2);
        }
    }

    @Nested
    class SubclassePropria {

        private static Caracteristica chamada(String nome) {
            return new Caracteristica(null, nome, 3, "Texto", null, null, null, null, false, null, null, null, null);
        }

        @Test
        void ganhaCodigosQueNaoSeRepetem() {
            Subclasse s = new Subclasse("x", "X", "mago", "", List.of(chamada("Véu"), chamada("Véu"), chamada("Eco")), null, false);
            assertThat(s.caracteristicas()).extracting(Caracteristica::codigo)
                    .containsExactly("proprio-veu", "proprio-veu-2", "proprio-eco");
            assertThat(new Subclasse("x", "X", "mago", "", s.caracteristicas(), null, false).caracteristicas())
                    .isEqualTo(s.caracteristicas());
        }

        @Test
        void contaOQueEstaErrado() {
            assertThat(new Subclasse("x", "X", "ninja", null, null, null, false).erros())
                    .contains("Escolha a classe", "A subclasse precisa de pelo menos uma característica");
            Caracteristica ruim = new Caracteristica(null, "Golpe", 25, "", null, null, null, null, false,
                    new Caracteristica.DanoExtra(null, null, Map.of(), false), null, null, null);
            assertThat(new Subclasse("x", "X", "mago", "", List.of(ruim), null, false).erros())
                    .contains("Golpe: o nível vai de 1 a 20", "Golpe: Diga em quais ataques o dano extra vale");
        }

        @Test
        void trocarDeSubclasseEsqueceSoOQueEraDela() {
            CaracteristicasDoPersonagem campeao = escolher(escolher(de("guerreiro", 10, "campeao"),
                    "guerreiro/estilo-de-luta", "defesa"), "campeao/estilo-de-luta-adicional", "duelo").esquecer("campeao");
            assertThat(campeao.estado().escolhas()).containsOnlyKeys("guerreiro/estilo-de-luta");
        }
    }
}
