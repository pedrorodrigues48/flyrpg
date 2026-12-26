package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Um item do catálogo, do SRD ou criado por alguém.
 *
 * @param pesoEmLibras peso de uma unidade, em libras como no SRD
 * @param preco        null quando não está à venda (os itens mágicos)
 * @param arma         o dano e as propriedades, quando a categoria é ARMA; senão, null
 * @param armadura     os números da armadura ou do escudo, quando a categoria é ARMADURA; senão, null
 * @param conteudo     o que vem dentro de um pacote
 * @param transporte   a velocidade e a carga de uma montaria ou embarcação
 * @param magico       null quando o item é comum
 */
public record Item(String codigo, String nome, CategoriaDeItem categoria, double pesoEmLibras, Preco preco,
                   Arma arma, GrupoDeItem grupo, String descricao, ValoresDeArmadura armadura,
                   List<Contido> conteudo, Transporte transporte, ItemMagico magico) {

    /** Separa o item mágico da base escolhida no código do inventário: "arma-1:espada-longa". */
    public static final String SEPARADOR = ":";

    private static final Pattern SO_O_BONUS = Pattern.compile("(?:Arma|Armadura) (\\+\\d)");

    /**
     * @param caBase                   a CA da armadura; no escudo é o bônus (+2)
     * @param forcaMinima              FOR mínima para não perder 10 de deslocamento (0 = nenhuma)
     * @param desvantagemEmFurtividade se atrapalha a Furtividade
     */
    public record ValoresDeArmadura(TipoDeArmadura tipo, int caBase, int forcaMinima, boolean desvantagemEmFurtividade) {

        public ValoresDeArmadura {
            if (tipo == null) {
                throw new IllegalArgumentException("Escolha o tipo da armadura");
            }
            if (tipo == TipoDeArmadura.ESCUDO ? caBase != 2 : caBase < 10 || caBase > 20) {
                throw new IllegalArgumentException(tipo == TipoDeArmadura.ESCUDO
                        ? "O escudo soma 2 na CA; o que passar disso é um efeito" : "A CA da armadura vai de 10 a 20");
            }
            if (forcaMinima < 0 || forcaMinima > 30) {
                throw new IllegalArgumentException("A FOR mínima vai de 0 a 30");
            }
        }
    }

    public record Contido(String codigo, int quantidade) {
    }

    /** Animais dizem quanto andam por rodada; barcos, quanto andam por hora. */
    public record Transporte(Integer deslocamentoEmPes, Double milhasPorHora, Integer cargaEmLibras) {
    }

    public Item {
        if (pesoEmLibras < 0) {
            throw new IllegalArgumentException("Peso não pode ser negativo: " + codigo);
        }
        if ((categoria == CategoriaDeItem.ARMA) != (arma != null)) {
            throw new IllegalArgumentException("Uma arma precisa do dano e das propriedades: " + codigo);
        }
        if ((categoria == CategoriaDeItem.ARMADURA) != (armadura != null)) {
            throw new IllegalArgumentException("Uma armadura precisa da CA: " + codigo);
        }
        conteudo = conteudo == null ? List.of() : List.copyOf(conteudo);
    }

    /** Um item que não é arma nem armadura. */
    public static Item comum(String codigo, String nome, CategoriaDeItem categoria, double pesoEmLibras, Preco preco) {
        return new Item(codigo, nome, categoria, pesoEmLibras, preco, null, null, null, null, null, null, null);
    }

    /** A armadura (ou o escudo) para a conta da CA. */
    public Armadura comoArmadura() {
        return armadura == null ? null : new Armadura(codigo, nome, armadura.tipo(), armadura.caBase(),
                armadura.forcaMinima(), armadura.desvantagemEmFurtividade(), pesoEmLibras);
    }

    public boolean ehEscudo() {
        return armadura != null && armadura.tipo() == TipoDeArmadura.ESCUDO;
    }

    public ItemMagico.Sintonia sintonia() {
        return magico == null ? null : magico.sintonia();
    }

    /** Um item mágico que pede para escolher a arma ou a armadura: "Arma +1" é uma espada longa, um arco... */
    public boolean pedeBase() {
        return magico != null && !magico.bases().isEmpty();
    }

    /** O item mágico feito de uma arma ou armadura comum: "Arma +1" com a espada longa é a "Espada longa +1". */
    public Item feitoDe(Item base) {
        if (!pedeBase() || !magico.bases().contains(base.codigo())) {
            throw new RegraVioladaException(List.of(nome + " não pode ser feito de " + base.nome()));
        }
        Matcher soOBonus = SO_O_BONUS.matcher(nome);
        String novoNome = soOBonus.matches() ? base.nome() + " " + soOBonus.group(1)
                : nome + " (" + base.nome().toLowerCase() + ")";
        ValoresDeArmadura valores = base.armadura();
        if (valores != null && magico.semPenalidades()) {
            valores = new ValoresDeArmadura(valores.tipo(), valores.caBase(), 0, false);
        }
        return new Item(codigo + SEPARADOR + base.codigo(), novoNome, base.categoria(), base.pesoEmLibras(), preco,
                base.arma(), grupo, descricao, valores, conteudo, transporte, magico.feitoDe(base.codigo()));
    }
}
