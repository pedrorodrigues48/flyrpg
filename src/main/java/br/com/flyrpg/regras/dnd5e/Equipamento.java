package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.Set;

/** O que o personagem veste, empunha e em que está sintonizado, e o que isso muda na ficha. */
public final class Equipamento {

    /** Regra: ninguém fica sintonizado em mais de três itens ao mesmo tempo. */
    public static final int SINTONIAS_MAXIMAS = 3;

    private static final Set<TipoDeEfeito> DO_ATAQUE = Set.of(TipoDeEfeito.ATAQUE, TipoDeEfeito.DANO);

    private Equipamento() {
    }

    /** Um item do inventário com o que ele faz. */
    public record Peca(Item item, List<Efeito> efeitos, boolean emUso, boolean sintonizada) {

        public Peca {
            efeitos = List.copyOf(efeitos);
        }

        /** O que não tem armadura, efeito nem sintonia (uma corda) não precisa ser "usado". */
        public boolean usavel() {
            return item.armadura() != null || item.sintonia() != null || !efeitosNaFicha().isEmpty();
        }

        /** Regra: sem a sintonia, o item que pede uma vale só como o item comum de que é feito. */
        private boolean aMagiaVale() {
            return item.sintonia() == null || sintonizada;
        }

        private List<Efeito> efeitosNaFicha() {
            return efeitos.stream().filter(e -> item.arma() == null || !DO_ATAQUE.contains(e.tipo())).toList();
        }

        /** O ataque e o dano de uma arma mágica valem só para ela mesma. */
        public int bonusDaArma(TipoDeEfeito tipo) {
            return item.arma() == null || !aMagiaVale() ? 0
                    : efeitos.stream().filter(e -> e.tipo() == tipo).mapToInt(Efeito::valor).sum();
        }

        private Peca com(boolean novoUso, boolean novaSintonia) {
            return new Peca(item, efeitos, novoUso, novaSintonia);
        }
    }

    /** @param armadura a armadura de corpo, ou null */
    public record Vestido(Armadura armadura, boolean escudo, List<Efeito> efeitos) {

        public static final Vestido NADA = new Vestido(null, false, List.of());
    }

    public static Vestido vestido(List<Peca> pecas) {
        List<Peca> emUso = pecas.stream().filter(Peca::emUso).toList();
        Armadura armadura = emUso.stream().filter(p -> p.item().armadura() != null && !p.item().ehEscudo())
                .map(p -> p.item().comoArmadura()).findFirst().orElse(null);
        boolean escudo = emUso.stream().anyMatch(p -> p.item().ehEscudo());
        List<Efeito> efeitos = emUso.stream().filter(Peca::aMagiaVale).flatMap(p -> p.efeitosNaFicha().stream()).toList();
        return new Vestido(armadura, escudo, efeitos);
    }

    /**
     * Começa ou para de usar um item. Vestir outra armadura (ou pegar outro escudo) tira a que estava,
     * e sintonizar já põe o item em uso.
     */
    public static List<Peca> usar(List<Peca> pecas, String codigo, boolean emUso, boolean sintonizada,
                                  Set<String> classes, Raca raca) {
        Peca alvo = pecas.stream().filter(p -> p.item().codigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new RegraVioladaException(List.of("Não tem esse item no inventário: " + codigo)));
        Item item = alvo.item();
        if ((emUso || sintonizada) && !alvo.usavel()) {
            throw new RegraVioladaException(List.of(item.nome() + " não muda nada na ficha: não precisa pôr em uso"));
        }
        if (sintonizada && !alvo.sintonizada()) {
            conferirSintonia(pecas, item, classes, raca);
        }
        boolean passaAUsar = emUso || (sintonizada && !alvo.sintonizada());
        return pecas.stream().map(p -> p == alvo ? p.com(passaAUsar, sintonizada)
                : passaAUsar && ocupaOMesmoLugar(p.item(), item) ? p.com(false, p.sintonizada()) : p).toList();
    }

    private static void conferirSintonia(List<Peca> pecas, Item item, Set<String> classes, Raca raca) {
        ItemMagico.Sintonia sintonia = item.sintonia();
        if (sintonia == null) {
            throw new RegraVioladaException(List.of(item.nome() + " não pede sintonia"));
        }
        if (!sintonia.serve(classes, raca.codigo())) {
            throw new RegraVioladaException(List.of("A sintonia com " + item.nome() + " só pode ser feita " + sintonia.quem()));
        }
        if (pecas.stream().filter(Peca::sintonizada).count() >= SINTONIAS_MAXIMAS) {
            throw new RegraVioladaException(List.of("Já está sintonizado em " + SINTONIAS_MAXIMAS
                    + " itens, que é o máximo: encerre uma sintonia antes"));
        }
    }

    private static boolean ocupaOMesmoLugar(Item um, Item outro) {
        return um.armadura() != null && outro.armadura() != null && um.ehEscudo() == outro.ehEscudo();
    }
}
