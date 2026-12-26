package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static br.com.flyrpg.regras.dnd5e.Atributo.CARISMA;
import static br.com.flyrpg.regras.dnd5e.Atributo.CONSTITUICAO;
import static br.com.flyrpg.regras.dnd5e.Atributo.DESTREZA;
import static br.com.flyrpg.regras.dnd5e.Atributo.FORCA;
import static br.com.flyrpg.regras.dnd5e.Pericia.ACROBACIA;
import static br.com.flyrpg.regras.dnd5e.Pericia.ARCANISMO;
import static br.com.flyrpg.regras.dnd5e.Pericia.ATLETISMO;
import static br.com.flyrpg.regras.dnd5e.Pericia.FURTIVIDADE;
import static br.com.flyrpg.regras.dnd5e.Pericia.INTUICAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.PERCEPCAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.PERSUASAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.RELIGIAO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CriadorDePersonagemTest {

    private final CriadorDePersonagem criador = new CriadorDePersonagem();

    /** Começa com o Thorin (anão da colina, guerreiro, acólito) e deixa trocar um campo por vez. */
    private static final class Pedido {
        String nome = "Thorin";
        String raca = "anao-da-colina";
        String classe = "guerreiro";
        String antecedente = "acolito";
        MetodoDeAtributos metodo = MetodoDeAtributos.VALORES_PADRAO;
        Atributos atributos = new Atributos(15, 10, 14, 8, 13, 12);
        List<Integer> rolados = List.of();
        Set<Pericia> periciasDaClasse = Set.of(ATLETISMO, PERCEPCAO);
        Set<Pericia> periciasDaRaca = Set.of();
        Set<Atributo> atributosDaRaca = Set.of();

        PedidoDeCriacao montar() {
            return new PedidoDeCriacao(nome, raca, classe, antecedente, metodo, atributos,
                    rolados, periciasDaClasse, periciasDaRaca, atributosDaRaca);
        }
    }

    private List<String> errosDe(Pedido pedido) {
        return assertThrows(RegraVioladaException.class, () -> criador.criar(pedido.montar())).erros();
    }

    private static boolean algumErroFalaDe(List<String> erros, String trecho) {
        return erros.stream().anyMatch(e -> e.contains(trecho));
    }

    @Test
    void racaSomaSeusBonusAosAtributos() {
        PersonagemCriado thorin = criador.criar(new Pedido().montar());

        assertEquals(new Atributos(15, 10, 16, 8, 14, 12), thorin.atributos());
    }

    @Test
    void periciasJuntamClasseEAntecedente() {
        PersonagemCriado thorin = criador.criar(new Pedido().montar());

        assertEquals(Set.of(ATLETISMO, PERCEPCAO, INTUICAO, RELIGIAO), thorin.pericias());
    }

    @Test
    void comecaNoNivel1ComSalvaguardasEDadoDeVidaDaClasse() {
        PersonagemCriado thorin = criador.criar(new Pedido().montar());

        assertEquals(1, thorin.nivel());
        assertEquals(Set.of(FORCA, CONSTITUICAO), thorin.salvaguardas());
        assertEquals(10, thorin.pvBase());
    }

    @Test
    void humanoGanhaMaisUmEmTodosOsAtributos() {
        Pedido pedido = new Pedido();
        pedido.raca = "humano";

        assertEquals(new Atributos(16, 11, 15, 9, 14, 13), criador.criar(pedido.montar()).atributos());
    }

    @Test
    void meioElfoEscolheDoisAtributosEDuasPericias() {
        Pedido pedido = new Pedido();
        pedido.raca = "meio-elfo";
        pedido.atributosDaRaca = Set.of(DESTREZA, CONSTITUICAO);
        pedido.periciasDaRaca = Set.of(FURTIVIDADE, PERSUASAO);

        PersonagemCriado criado = criador.criar(pedido.montar());

        assertEquals(new Atributos(15, 11, 15, 8, 13, 14), criado.atributos());
        assertTrue(criado.pericias().containsAll(Set.of(FURTIVIDADE, PERSUASAO)));
    }

    @Test
    void meioElfoNaoPodeEscolherCarismaProMaisUm() {
        Pedido pedido = new Pedido();
        pedido.raca = "meio-elfo";
        pedido.atributosDaRaca = Set.of(CARISMA, CONSTITUICAO);
        pedido.periciasDaRaca = Set.of(FURTIVIDADE, PERSUASAO);

        assertTrue(algumErroFalaDe(errosDe(pedido), "não pode escolher CAR"));
    }

    @Test
    void racaQueNaoEscolheNaoAceitaEscolhas() {
        Pedido pedido = new Pedido();
        pedido.atributosDaRaca = Set.of(DESTREZA);
        pedido.periciasDaRaca = Set.of(ACROBACIA);

        List<String> erros = errosDe(pedido);
        assertTrue(erros.contains("Anão da Colina não escolhe atributo pra ganhar +1: os bônus da raça já vêm prontos"));
        assertTrue(erros.contains("Anão da Colina não escolhe perícia: as da raça já vêm prontas"));
    }

    @Test
    void meioElfoQueEscolheMenosOuveQuantosFaltam() {
        Pedido pedido = new Pedido();
        pedido.raca = "meio-elfo";
        pedido.atributosDaRaca = Set.of(DESTREZA);
        pedido.periciasDaRaca = Set.of(FURTIVIDADE);

        List<String> erros = errosDe(pedido);
        assertTrue(erros.contains("Meio-Elfo escolhe 2 atributos pra ganhar +1, vieram 1"));
        assertTrue(erros.contains("Meio-Elfo escolhe 2 perícias, vieram 1"));
    }

    @Test
    void periciaQueJaVemDoAntecedenteNaoPodeSerEscolhidaDeNovo() {
        Pedido pedido = new Pedido();
        pedido.periciasDaClasse = Set.of(ATLETISMO, INTUICAO);

        assertTrue(algumErroFalaDe(errosDe(pedido), "Intuição já vem da raça ou do antecedente"));
    }

    @Test
    void periciaQueJaVemDaRacaNaoPodeSerEscolhidaDeNovo() {
        Pedido pedido = new Pedido();
        pedido.raca = "alto-elfo";

        assertTrue(algumErroFalaDe(errosDe(pedido), "Percepção já vem da raça ou do antecedente"));
    }

    @Test
    void periciaForaDaListaDaClasseEhRecusada() {
        Pedido pedido = new Pedido();
        pedido.periciasDaClasse = Set.of(ATLETISMO, ARCANISMO);

        assertTrue(algumErroFalaDe(errosDe(pedido), "Arcanismo não está na lista de perícias de Guerreiro"));
    }

    @Test
    void quantidadeErradaDePericiasDaClasseEhRecusada() {
        Pedido pedido = new Pedido();
        pedido.periciasDaClasse = Set.of(ATLETISMO);

        assertTrue(algumErroFalaDe(errosDe(pedido), "Guerreiro escolhe 2 perícias, vieram 1"));
    }

    @Test
    void todosOsErrosVemJuntos() {
        Pedido pedido = new Pedido();
        pedido.nome = "  ";
        pedido.raca = "orc-espacial";
        pedido.classe = "ninja";
        pedido.antecedente = "pirata";

        List<String> erros = errosDe(pedido);

        assertEquals(4, erros.size());
        assertTrue(algumErroFalaDe(erros, "Dê um nome"));
        assertTrue(algumErroFalaDe(erros, "orc-espacial"));
        assertTrue(algumErroFalaDe(erros, "ninja"));
        assertTrue(algumErroFalaDe(erros, "pirata"));
    }

    @Test
    void valoresPadraoRepetidosSaoRecusados() {
        Pedido pedido = new Pedido();
        pedido.atributos = new Atributos(15, 15, 14, 8, 13, 12);

        assertTrue(algumErroFalaDe(errosDe(pedido), "exatamente uma vez"));
    }

    @Test
    void compraDePontosDentroDos27EhAceita() {
        Pedido pedido = new Pedido();
        pedido.metodo = MetodoDeAtributos.COMPRA_DE_PONTOS;
        pedido.atributos = new Atributos(15, 15, 15, 8, 8, 8);

        assertEquals(new Atributos(15, 15, 17, 8, 9, 8), criador.criar(pedido.montar()).atributos());
    }

    @Test
    void compraDePontosAcimaDe27EhRecusada() {
        Pedido pedido = new Pedido();
        pedido.metodo = MetodoDeAtributos.COMPRA_DE_PONTOS;
        pedido.atributos = new Atributos(15, 15, 15, 15, 8, 8);

        assertTrue(algumErroFalaDe(errosDe(pedido), "máximo é 27"));
    }

    @Test
    void rolagemUsaOsValoresRolados() {
        Pedido pedido = new Pedido();
        pedido.metodo = MetodoDeAtributos.ROLAGEM;
        pedido.rolados = List.of(17, 9, 12, 12, 14, 6);
        pedido.atributos = new Atributos(17, 12, 14, 6, 12, 9);

        assertEquals(new Atributos(17, 12, 16, 6, 13, 9), criador.criar(pedido.montar()).atributos());
    }

    @Test
    void rolagemComValoresDiferentesDosRoladosEhRecusada() {
        Pedido pedido = new Pedido();
        pedido.metodo = MetodoDeAtributos.ROLAGEM;
        pedido.rolados = List.of(17, 9, 12, 12, 14, 6);
        pedido.atributos = new Atributos(18, 12, 14, 6, 12, 9);

        assertTrue(algumErroFalaDe(errosDe(pedido), "exatamente uma vez"));
    }

    @Test
    void nomeLongoDemaisEhRecusado() {
        Pedido pedido = new Pedido();
        pedido.nome = "a".repeat(61);

        assertTrue(algumErroFalaDe(errosDe(pedido), "no máximo 60"));
    }

    @Test
    void nomeGanhaEspacosDasPontasCortados() {
        Pedido pedido = new Pedido();
        pedido.nome = "  Thorin  ";

        assertEquals("Thorin", criador.criar(pedido.montar()).nome());
    }

    /** As perícias do guerreiro que sobram são menos que as duas que ele escolhe. */
    @Test
    void quemJaSabeQuaseTudoDaClasseEscolheQualquerPericia() {
        Set<Pericia> daLista = Classes.GUERREIRO.opcoesDePericia();
        Set<Pericia> quaseTodas = daLista.stream().sorted().skip(1).collect(java.util.stream.Collectors.toSet());

        assertThat(CriadorDePersonagem.opcoesDaClasse(Classes.GUERREIRO, Set.of())).isEqualTo(daLista);
        assertThat(CriadorDePersonagem.opcoesDaClasse(Classes.GUERREIRO, quaseTodas)).hasSize(Pericia.values().length);
    }
}
