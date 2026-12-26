package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd.Entrada;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques.ArmaCarregada;
import br.com.flyrpg.regras.dnd5e.Equipamento.Peca;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import br.com.flyrpg.regras.dnd5e.srd.Treinos;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Vestir, sintonizar e o que isso muda na ficha e nos ataques. */
class EquipamentoTest {

    private static final Map<String, Entrada> CATALOGO = Stream.of("armas", "equipamentos", "itens-magicos")
            .flatMap(nome -> SrdDeTeste.catalogo(nome).stream()).collect(Collectors.toMap(Entrada::codigo, e -> e));

    private static Item item(String codigo) {
        String[] partes = codigo.split(":");
        Item item = SrdDeTeste.regra(CATALOGO.get(partes[0]), Item.class);
        return partes.length == 1 ? item : item.feitoDe(item(partes[1]));
    }

    private static Peca guardado(String codigo) {
        return new Peca(item(codigo), CATALOGO.get(codigo.split(":")[0]).efeitos(), false, false);
    }

    private static List<Peca> usar(List<Peca> pecas, String codigo, boolean sintonizar) {
        return Equipamento.usar(pecas, codigo, true, sintonizar, Set.of("guerreiro"), Racas.ANAO_DA_COLINA);
    }

    /** Guerreiro 4, FOR 15 DES 14 CON 14, usando tudo isto (e sintonizado no que pede sintonia). */
    private static DadosDaFicha com(String... codigos) {
        List<Peca> pecas = Stream.of(codigos).map(EquipamentoTest::guardado).toList();
        for (String codigo : codigos) {
            pecas = usar(pecas, codigo, item(codigo).sintonia() != null);
        }
        return new DadosDaFicha(Racas.HUMANO, Classes.GUERREIRO, 4, new Atributos(15, 14, 14, 10, 12, 8),
                Set.of(Pericia.ATLETISMO), Set.of(), Classes.GUERREIRO.salvaguardas(), 28, null, false)
                .vestindo(Equipamento.vestido(pecas));
    }

    private static Ficha ficha(String... codigos) {
        return new CalculadoraDeFicha().calcular(com(codigos));
    }

    @Test
    void semNadaEmUsoAFichaEAMesmaDeSempre() {
        Ficha ficha = ficha();
        assertThat(ficha.classeDeArmadura()).isEqualTo(12);
        assertThat(ficha.pvMaximo()).isEqualTo(36);
        assertThat(ficha.resistencias()).isEmpty();
    }

    @Test
    void oMantoDeProtecaoSomaNaCaENasSalvaguardas() {
        Ficha ficha = ficha("manto-da-protecao");
        assertThat(ficha.classeDeArmadura()).isEqualTo(13);
        assertThat(ficha.salvaguarda(Atributo.FORCA)).isEqualTo(2 + 2 + 1);
        assertThat(ficha.salvaguarda(Atributo.CARISMA)).isEqualTo(-1 + 1);
    }

    @Test
    void armaduraEEscudoMagicosSomamOBonus() {
        assertThat(ficha("cota-de-malha", "escudo").classeDeArmadura()).isEqualTo(18);
        assertThat(ficha("armadura-1:cota-de-malha", "escudo-animado").classeDeArmadura()).isEqualTo(19);
    }

    @Test
    void asBracadeirasDeDefesaSoValemSemArmaduraESemEscudo() {
        assertThat(ficha("bracadeiras-de-defesa").classeDeArmadura()).isEqualTo(14);
        assertThat(ficha("bracadeiras-de-defesa", "escudo").classeDeArmadura()).isEqualTo(14);
        assertThat(ficha("bracadeiras-de-defesa", "couro").classeDeArmadura()).isEqualTo(13);
    }

    @Test
    void asManoplasPassamAForcaPara19SoSeElaForMenor() {
        assertThat(ficha("manoplas-da-forca-do-ogro").valores().forca()).isEqualTo(19);
        DadosDaFicha forte = new DadosDaFicha(Racas.HUMANO, Classes.GUERREIRO, 8, new Atributos(20, 14, 14, 10, 12, 8),
                Set.of(), Set.of(), Set.of(), 52, null, false, List.of(new Efeito(TipoDeEfeito.ATRIBUTO_MINIMO, "FORCA", 19)));
        assertThat(forte.atributosComEfeitos().forca()).isEqualTo(20);
    }

    @Test
    void oBonusDeAtributoParaEm20MasNaoDiminuiQuemJaPassou() {
        Efeito maisDois = new Efeito(TipoDeEfeito.ATRIBUTO, "FORCA", 2);
        assertThat(comForca(19, maisDois)).isEqualTo(20);
        assertThat(comForca(22, maisDois)).isEqualTo(22);
        assertThat(comForca(10, maisDois, new Efeito(TipoDeEfeito.ATRIBUTO_MINIMO, "FORCA", 21))).isEqualTo(21);
        assertThat(comForca(2, new Efeito(TipoDeEfeito.ATRIBUTO, "FORCA", -4))).isEqualTo(1);
    }

    private static int comForca(int forca, Efeito... efeitos) {
        return new DadosDaFicha(Racas.HUMANO, Classes.GUERREIRO, 1, new Atributos(forca, 10, 10, 10, 10, 10), Set.of(),
                Set.of(), Set.of(), 10, null, false, List.of(efeitos)).atributosComEfeitos().forca();
    }

    @Test
    void oAmuletoDaSaudeMudaOPvMaximo() {
        // CON 14 (+2) vira 19 (+4): +2 por nível, no nível 4
        assertThat(ficha("amuleto-da-saude").pvMaximo()).isEqualTo(36 + 8);
    }

    @Test
    void osDemaisEfeitosEntramCadaUmNoSeuLugar() {
        DadosDaFicha dados = new DadosDaFicha(Racas.HUMANO, Classes.MAGO, 4, new Atributos(10, 14, 10, 16, 10, 10),
                Set.of(Pericia.ARCANISMO), Set.of(), Set.of(), 20, null, false, List.of(
                new Efeito(TipoDeEfeito.CA_BASE, null, 15), new Efeito(TipoDeEfeito.PROFICIENCIA, null, 1),
                new Efeito(TipoDeEfeito.INICIATIVA, null, 1), new Efeito(TipoDeEfeito.PERICIA, null, 1),
                new Efeito(TipoDeEfeito.PV, null, 5), new Efeito(TipoDeEfeito.PV_POR_NIVEL, null, 1),
                new Efeito(TipoDeEfeito.DESLOCAMENTO, null, 10), new Efeito(TipoDeEfeito.RESISTENCIA, "FOGO", null),
                new Efeito(TipoDeEfeito.ATAQUE_DE_MAGIA, null, 2), new Efeito(TipoDeEfeito.CD_DE_MAGIA, null, 1)));
        Ficha ficha = new CalculadoraDeFicha().calcular(dados);

        assertThat(ficha.classeDeArmadura()).isEqualTo(17);
        assertThat(ficha.bonusDeProficiencia()).isEqualTo(3);
        assertThat(ficha.iniciativa()).isEqualTo(3);
        assertThat(ficha.pericia(Pericia.ARCANISMO)).isEqualTo(3 + 3 + 1);
        assertThat(ficha.percepcaoPassiva()).isEqualTo(11);
        assertThat(ficha.pvMaximo()).isEqualTo(20 + 5 + 4);
        assertThat(ficha.deslocamento()).isEqualTo(40);
        assertThat(ficha.resistencias()).containsExactly(TipoDeDano.FOGO);
        Conjuracao mago = br.com.flyrpg.regras.dnd5e.srd.Conjuracoes.da(Classes.MAGO).orElseThrow();
        assertThat(mago.bonusDeAtaque(ficha)).isEqualTo(3 + 3 + 2);
        assertThat(mago.cd(ficha)).isEqualTo(8 + 3 + 3 + 1);
    }

    @Test
    void soSintonizaEmTresItens() {
        List<Peca> pecas = Stream.of("manto-da-protecao", "anel-da-protecao", "amuleto-da-saude", "manoplas-da-forca-do-ogro")
                .map(EquipamentoTest::guardado).toList();
        for (Peca peca : pecas.subList(0, 3)) {
            pecas = usar(pecas, peca.item().codigo(), true);
        }
        List<Peca> tres = pecas;
        assertThatThrownBy(() -> usar(tres, "manoplas-da-forca-do-ogro", true)).isInstanceOf(RegraVioladaException.class)
                .hasMessageContaining("máximo");
        // Mexer em um dos três não conta como mais um
        assertThat(usar(tres, "anel-da-protecao", true).stream().filter(Peca::sintonizada)).hasSize(3);
    }

    @Test
    void semSintoniaOItemSoValeComoOComum() {
        List<Peca> semSintonia = usar(List.of(guardado("manto-da-protecao")), "manto-da-protecao", false);
        assertThat(Equipamento.vestido(semSintonia).efeitos()).isEmpty();
        assertThat(guardado("lamina-solar").bonusDaArma(TipoDeEfeito.ATAQUE)).isZero();
        assertThat(usar(List.of(guardado("lamina-solar")), "lamina-solar", true).getFirst()
                .bonusDaArma(TipoDeEfeito.ATAQUE)).isEqualTo(2);
    }

    @Test
    void aSintoniaConfereAClasseEARaca() {
        assertThatThrownBy(() -> usar(List.of(guardado("cajado-do-poder")), "cajado-do-poder", true))
                .hasMessageContaining("só pode ser feita por um");
        List<Peca> martelo = List.of(guardado("arremessador-anao"));
        assertThat(usar(martelo, "arremessador-anao", true).getFirst().sintonizada()).isTrue();
        assertThatThrownBy(() -> Equipamento.usar(martelo, "arremessador-anao", true, true, Set.of("guerreiro"), Racas.HUMANO))
                .isInstanceOf(RegraVioladaException.class);
    }

    @Test
    void umaArmaduraEUmEscudoPorVez() {
        List<Peca> pecas = Stream.of("cota-de-malha", "couro", "escudo", "escudo-animado").map(EquipamentoTest::guardado).toList();
        for (Peca peca : pecas) {
            pecas = usar(pecas, peca.item().codigo(), false);
        }
        assertThat(pecas).filteredOn(Peca::emUso).extracting(p -> p.item().codigo()).containsExactly("couro", "escudo-animado");
    }

    @Test
    void cordaNaoSeUsaEItemSemSintoniaNaoSintoniza() {
        assertThatThrownBy(() -> usar(List.of(guardado("corda-de-seda")), "corda-de-seda", false))
                .hasMessageContaining("não muda nada");
        assertThatThrownBy(() -> usar(List.of(guardado("cota-de-malha")), "cota-de-malha", true))
                .hasMessageContaining("não pede sintonia");
    }

    @Test
    void oMitralTiraAsPenalidades() {
        Armadura mitral = item("armadura-de-mitral:placas").comoArmadura();
        assertThat(mitral.caBase()).isEqualTo(18);
        assertThat(mitral.forcaMinima()).isZero();
        assertThat(mitral.desvantagemEmFurtividade()).isFalse();
    }

    @Test
    void aArmaMagicaSomaSoNelaEAProficienciaVemDaBase() {
        Item arco = item("arma-2:arco-longo");
        TreinoComArmas elfo = Treinos.de(Classes.MAGO, Racas.ALTO_ELFO);
        ArmaCarregada carregada = new ArmaCarregada(arco.codigo(), arco.nome(), arco.magico().base(), arco.arma(), 2, 2);
        Ataque ataque = new CalculadoraDeAtaques().calcular(com("bracadeiras-do-arqueiro"), elfo, List.of(carregada)).getFirst();

        assertThat(ataque.proficiente()).isTrue();
        assertThat(ataque.formas().getFirst().bonus()).isEqualTo(2 + 2 + 2); // DES, proficiência, arma
        assertThat(ataque.formas().getFirst().dano()).isEqualTo("1d8+6"); // DES, arma, braçadeiras
    }
}
