package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.regras.RegraVioladaException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Sorteia um tesouro que vale o que o mestre pediu. As tabelas de tesouro não estão no SRD: aqui quem manda
 * é o valor. Uma parte vira coisas do catálogo, pelo preço delas, e o resto vira moedas. A soma fecha certinho.
 * Os itens mágicos vêm por fora, porque o SRD não dá preço a eles.
 */
public final class GeradorDeTesouro {

    public static final int VALOR_MAXIMO_EM_PO = 100_000;
    public static final int MAGICOS_MAXIMOS = 5;

    /** Ninguém acha um navio dentro de um baú, e o pacote é coisa de loja. */
    private static final Set<GrupoDeItem> FORA = EnumSet.of(GrupoDeItem.MAGICO, GrupoDeItem.MONTARIA,
            GrupoDeItem.VEICULO, GrupoDeItem.EMBARCACAO, GrupoDeItem.PACOTE);
    private static final int OBJETOS_NO_MAXIMO = 3;
    /** Daqui para cima aparece platina. */
    private static final int RICO_EM_PC = 100_000;
    /** O cobre e a prata são trocados: não crescem junto com o tesouro, senão ninguém carrega. */
    private static final int BASE_DOS_TROCADOS_EM_PC = 10_000;

    /** @param valorEmPo quanto valem as moedas e as coisas comuns juntas */
    public record Pedido(int valorEmPo, boolean objetos, int magicos, Set<ItemMagico.Raridade> raridades) {

        public Pedido {
            raridades = raridades == null ? Set.of() : Set.copyOf(raridades);
            if (valorEmPo < 0 || valorEmPo > VALOR_MAXIMO_EM_PO) {
                throw new RegraVioladaException(List.of("O valor vai de 0 a " + VALOR_MAXIMO_EM_PO + " PO"));
            }
            if (magicos < 0 || magicos > MAGICOS_MAXIMOS) {
                throw new RegraVioladaException(List.of("São até " + MAGICOS_MAXIMOS + " itens mágicos por vez"));
            }
            if (valorEmPo == 0 && magicos == 0) {
                throw new RegraVioladaException(List.of("Diga quanto vale o tesouro, ou peça um item mágico"));
            }
            if (magicos > 0 && raridades.isEmpty()) {
                throw new RegraVioladaException(List.of("Escolha a raridade dos itens mágicos"));
            }
        }
    }

    public record Achado(Item item, int quantidade) {
    }

    public record Tesouro(Bolsa moedas, List<Achado> itens) {
    }

    private final Map<String, Item> catalogo;
    private final FonteAleatoria fonte;

    public GeradorDeTesouro(Collection<Item> catalogo, FonteAleatoria fonte) {
        this.catalogo = new LinkedHashMap<>();
        catalogo.forEach(item -> this.catalogo.put(item.codigo(), item));
        this.fonte = fonte;
    }

    public Tesouro gerar(Pedido pedido) {
        List<Item> achados = new ArrayList<>();
        int resta = pedido.valorEmPo() * Moeda.PO.valorEmPc();
        if (pedido.objetos()) {
            for (int faltam = fonte.rolar(OBJETOS_NO_MAXIMO); faltam > 0; faltam--) {
                int cabe = resta / 2;
                int valeAPena = resta / 20;
                List<Item> cabem = catalogo.values().stream()
                        .filter(i -> i.preco() != null && !FORA.contains(i.grupo()))
                        .filter(i -> i.preco().emPc() > 0 && i.preco().emPc() >= valeAPena && i.preco().emPc() <= cabe)
                        .toList();
                if (cabem.isEmpty()) {
                    break;
                }
                Item item = sortear(cabem);
                achados.add(item);
                resta -= item.preco().emPc();
            }
        }
        for (int i = 0; i < pedido.magicos(); i++) {
            achados.add(magico(pedido.raridades()));
        }
        return new Tesouro(moedas(resta), juntar(achados));
    }

    private Item magico(Set<ItemMagico.Raridade> raridades) {
        List<Item> destes = catalogo.values().stream()
                .filter(i -> i.magico() != null && i.magico().variantes().isEmpty()
                        && raridades.contains(i.magico().raridade()))
                .toList();
        if (destes.isEmpty()) {
            throw new RegraVioladaException(List.of("O catálogo não tem item mágico dessa raridade"));
        }
        Item item = sortear(destes);
        return item.pedeBase() ? item.feitoDe(catalogo.get(sortear(item.magico().bases()))) : item;
    }

    private Bolsa moedas(int emPc) {
        int resta = emPc;
        int pl = resta < RICO_EM_PC ? 0 : resta / 10 * fonte.rolar(4) / Moeda.PL.valorEmPc();
        resta -= pl * Moeda.PL.valorEmPc();
        int trocados = Math.min(resta, BASE_DOS_TROCADOS_EM_PC);
        int pp = trocados / 20 * fonte.rolar(4) / Moeda.PP.valorEmPc();
        int pc = trocados / 100 * fonte.rolar(4);
        resta -= pp * Moeda.PP.valorEmPc() + pc;
        return Bolsa.comValor(resta).mais(new Bolsa(pc, pp, 0, 0, pl));
    }

    private static List<Achado> juntar(List<Item> itens) {
        Map<String, Achado> juntos = new LinkedHashMap<>();
        itens.forEach(i -> juntos.merge(i.codigo(), new Achado(i, 1),
                (a, b) -> new Achado(a.item(), a.quantidade() + b.quantidade())));
        return List.copyOf(juntos.values());
    }

    private <T> T sortear(List<T> lista) {
        return lista.get(fonte.rolar(lista.size()) - 1);
    }
}
