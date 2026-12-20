package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.ProgressaoDeClasse.AUMENTOS_PADRAO;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.ProgressaoDeClasse;

/**
 * O que cada classe do SRD 5.1 ganha em cada nível (só os nomes, traduzidos do SRD).
 * Os níveis sem nada novo além de PV e proficiência ficam de fora.
 */
public final class Progressoes {

    public static final ProgressaoDeClasse BARBARO = new ProgressaoDeClasse("barbaro", Map.ofEntries(
            nivel(1, "Fúria", "Defesa sem Armadura"),
            nivel(2, "Ataque Descuidado", "Sentido de Perigo"),
            nivel(3, "Caminho Primitivo"),
            nivel(5, "Ataque Extra", "Movimento Rápido"),
            nivel(6, "Característica do Caminho Primitivo"),
            nivel(7, "Instinto Selvagem"),
            nivel(9, "Crítico Brutal (1 dado)"),
            nivel(10, "Característica do Caminho Primitivo"),
            nivel(11, "Fúria Implacável"),
            nivel(13, "Crítico Brutal (2 dados)"),
            nivel(14, "Característica do Caminho Primitivo"),
            nivel(15, "Fúria Persistente"),
            nivel(17, "Crítico Brutal (3 dados)"),
            nivel(18, "Poder Indomável"),
            nivel(20, "Campeão Primitivo")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse BARDO = new ProgressaoDeClasse("bardo", Map.ofEntries(
            nivel(1, "Conjuração", "Inspiração de Bardo (d6)"),
            nivel(2, "Pau para Toda Obra", "Canção de Descanso (d6)"),
            nivel(3, "Colégio de Bardo", "Especialização"),
            nivel(5, "Inspiração de Bardo (d8)", "Fonte de Inspiração"),
            nivel(6, "Contraencanto", "Característica do Colégio de Bardo"),
            nivel(9, "Canção de Descanso (d8)"),
            nivel(10, "Inspiração de Bardo (d10)", "Especialização", "Segredos Mágicos"),
            nivel(13, "Canção de Descanso (d10)"),
            nivel(14, "Segredos Mágicos", "Característica do Colégio de Bardo"),
            nivel(15, "Inspiração de Bardo (d12)"),
            nivel(17, "Canção de Descanso (d12)"),
            nivel(18, "Segredos Mágicos"),
            nivel(20, "Inspiração Superior")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse CLERIGO = new ProgressaoDeClasse("clerigo", Map.ofEntries(
            nivel(1, "Conjuração", "Domínio Divino"),
            nivel(2, "Canalizar Divindade (1 por descanso)", "Característica do Domínio Divino"),
            nivel(5, "Destruir Mortos-Vivos (ND 1/2)"),
            nivel(6, "Canalizar Divindade (2 por descanso)", "Característica do Domínio Divino"),
            nivel(8, "Destruir Mortos-Vivos (ND 1)", "Característica do Domínio Divino"),
            nivel(10, "Intervenção Divina"),
            nivel(11, "Destruir Mortos-Vivos (ND 2)"),
            nivel(14, "Destruir Mortos-Vivos (ND 3)"),
            nivel(17, "Destruir Mortos-Vivos (ND 4)", "Característica do Domínio Divino"),
            nivel(18, "Canalizar Divindade (3 por descanso)"),
            nivel(20, "Intervenção Divina Aprimorada")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse DRUIDA = new ProgressaoDeClasse("druida", Map.ofEntries(
            nivel(1, "Druídico", "Conjuração"),
            nivel(2, "Forma Selvagem", "Círculo Druídico"),
            nivel(4, "Forma Selvagem Aprimorada"),
            nivel(6, "Característica do Círculo Druídico"),
            nivel(8, "Forma Selvagem Aprimorada"),
            nivel(10, "Característica do Círculo Druídico"),
            nivel(14, "Característica do Círculo Druídico"),
            nivel(18, "Corpo Atemporal", "Magias de Fera"),
            nivel(20, "Arquidruida")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse GUERREIRO = new ProgressaoDeClasse("guerreiro", Map.ofEntries(
            nivel(1, "Estilo de Luta", "Retomar o Fôlego"),
            nivel(2, "Surto de Ação (1 uso)"),
            nivel(3, "Arquétipo Marcial"),
            nivel(5, "Ataque Extra"),
            nivel(7, "Característica do Arquétipo Marcial"),
            nivel(9, "Indomável (1 uso)"),
            nivel(10, "Característica do Arquétipo Marcial"),
            nivel(11, "Ataque Extra (2)"),
            nivel(13, "Indomável (2 usos)"),
            nivel(15, "Característica do Arquétipo Marcial"),
            nivel(17, "Surto de Ação (2 usos)", "Indomável (3 usos)"),
            nivel(18, "Característica do Arquétipo Marcial"),
            nivel(20, "Ataque Extra (3)")), Set.of(4, 6, 8, 12, 14, 16, 19));

    public static final ProgressaoDeClasse MONGE = new ProgressaoDeClasse("monge", Map.ofEntries(
            nivel(1, "Defesa sem Armadura", "Artes Marciais"),
            nivel(2, "Ki", "Movimento sem Armadura"),
            nivel(3, "Tradição Monástica", "Defletir Projéteis"),
            nivel(4, "Queda Lenta"),
            nivel(5, "Ataque Extra", "Ataque Atordoante"),
            nivel(6, "Golpes de Ki", "Característica da Tradição Monástica"),
            nivel(7, "Evasão", "Mente Tranquila"),
            nivel(9, "Movimento sem Armadura Aprimorado"),
            nivel(10, "Pureza do Corpo"),
            nivel(11, "Característica da Tradição Monástica"),
            nivel(13, "Idioma do Sol e da Lua"),
            nivel(14, "Alma de Diamante"),
            nivel(15, "Corpo Atemporal"),
            nivel(17, "Característica da Tradição Monástica"),
            nivel(18, "Corpo Vazio"),
            nivel(20, "Autoperfeição")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse PALADINO = new ProgressaoDeClasse("paladino", Map.ofEntries(
            nivel(1, "Sentido Divino", "Cura pelas Mãos"),
            nivel(2, "Estilo de Luta", "Conjuração", "Destruição Divina"),
            nivel(3, "Saúde Divina", "Juramento Sagrado"),
            nivel(5, "Ataque Extra"),
            nivel(6, "Aura de Proteção"),
            nivel(7, "Característica do Juramento Sagrado"),
            nivel(10, "Aura de Coragem"),
            nivel(11, "Destruição Divina Aprimorada"),
            nivel(14, "Toque Purificador"),
            nivel(15, "Característica do Juramento Sagrado"),
            nivel(18, "Auras Aprimoradas"),
            nivel(20, "Característica do Juramento Sagrado")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse PATRULHEIRO = new ProgressaoDeClasse("patrulheiro", Map.ofEntries(
            nivel(1, "Inimigo Favorito", "Explorador Natural"),
            nivel(2, "Estilo de Luta", "Conjuração"),
            nivel(3, "Arquétipo de Patrulheiro", "Consciência Primitiva"),
            nivel(5, "Ataque Extra"),
            nivel(6, "Inimigo Favorito Aprimorado", "Explorador Natural Aprimorado"),
            nivel(7, "Característica do Arquétipo de Patrulheiro"),
            nivel(8, "Passo da Terra"),
            nivel(10, "Explorador Natural Aprimorado", "Camuflagem Natural"),
            nivel(11, "Característica do Arquétipo de Patrulheiro"),
            nivel(14, "Inimigo Favorito Aprimorado", "Desaparecer"),
            nivel(15, "Característica do Arquétipo de Patrulheiro"),
            nivel(18, "Sentidos Selvagens"),
            nivel(20, "Matador de Inimigos")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse LADINO = new ProgressaoDeClasse("ladino", Map.ofEntries(
            nivel(1, "Especialização", "Ataque Furtivo", "Gíria de Ladrão"),
            nivel(2, "Ação Ardilosa"),
            nivel(3, "Arquétipo de Ladino"),
            nivel(5, "Esquiva Sobrenatural"),
            nivel(6, "Especialização"),
            nivel(7, "Evasão"),
            nivel(9, "Característica do Arquétipo de Ladino"),
            nivel(11, "Talento Confiável"),
            nivel(13, "Característica do Arquétipo de Ladino"),
            nivel(14, "Sentido Cego"),
            nivel(15, "Mente Escorregadia"),
            nivel(17, "Característica do Arquétipo de Ladino"),
            nivel(18, "Elusivo"),
            nivel(20, "Golpe de Sorte")), Set.of(4, 8, 10, 12, 16, 19));

    public static final ProgressaoDeClasse FEITICEIRO = new ProgressaoDeClasse("feiticeiro", Map.ofEntries(
            nivel(1, "Conjuração", "Origem de Feitiçaria"),
            nivel(2, "Fonte de Magia"),
            nivel(3, "Metamagia"),
            nivel(6, "Característica da Origem de Feitiçaria"),
            nivel(10, "Metamagia"),
            nivel(14, "Característica da Origem de Feitiçaria"),
            nivel(17, "Metamagia"),
            nivel(18, "Característica da Origem de Feitiçaria"),
            nivel(20, "Restauração Feiticeira")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse BRUXO = new ProgressaoDeClasse("bruxo", Map.ofEntries(
            nivel(1, "Patrono Sobrenatural", "Magia de Pacto"),
            nivel(2, "Invocações Místicas"),
            nivel(3, "Dádiva do Pacto"),
            nivel(6, "Característica do Patrono Sobrenatural"),
            nivel(10, "Característica do Patrono Sobrenatural"),
            nivel(11, "Arcano Místico (6º círculo)"),
            nivel(13, "Arcano Místico (7º círculo)"),
            nivel(14, "Característica do Patrono Sobrenatural"),
            nivel(15, "Arcano Místico (8º círculo)"),
            nivel(17, "Arcano Místico (9º círculo)"),
            nivel(20, "Mestre Místico")), AUMENTOS_PADRAO);

    public static final ProgressaoDeClasse MAGO = new ProgressaoDeClasse("mago", Map.ofEntries(
            nivel(1, "Conjuração", "Recuperação Arcana"),
            nivel(2, "Tradição Arcana"),
            nivel(6, "Característica da Tradição Arcana"),
            nivel(10, "Característica da Tradição Arcana"),
            nivel(14, "Característica da Tradição Arcana"),
            nivel(18, "Domínio de Magia"),
            nivel(20, "Magias Assinatura")), AUMENTOS_PADRAO);

    private static final List<ProgressaoDeClasse> TODAS = List.of(
            BARBARO, BARDO, CLERIGO, DRUIDA, GUERREIRO, MONGE,
            PALADINO, PATRULHEIRO, LADINO, FEITICEIRO, BRUXO, MAGO);

    private Progressoes() {
    }

    public static List<ProgressaoDeClasse> todas() {
        return TODAS;
    }

    /** A progressão da classe. Toda classe do SRD tem uma; se faltar, é erro no catálogo. */
    public static ProgressaoDeClasse da(Classe classe) {
        return TODAS.stream()
                .filter(p -> p.codigoDaClasse().equals(classe.codigo()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Classe sem progressão no catálogo: " + classe.codigo()));
    }

    public static Optional<ProgressaoDeClasse> porCodigo(String codigoDaClasse) {
        return TODAS.stream().filter(p -> p.codigoDaClasse().equals(codigoDaClasse)).findFirst();
    }

    private static Map.Entry<Integer, List<String>> nivel(int nivel, String... caracteristicas) {
        return Map.entry(nivel, List.of(caracteristicas));
    }
}
