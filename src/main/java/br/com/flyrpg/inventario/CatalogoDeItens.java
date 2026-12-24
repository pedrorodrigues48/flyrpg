package br.com.flyrpg.inventario;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Acha um item pelo código do inventário. Quando o item mágico pede uma base, o código junta os dois:
 * "arma-1:espada-longa" é a "Espada longa +1".
 */
@Component
public class CatalogoDeItens {

    /** Um item e o que ele muda na ficha. */
    public record Achado(Item item, List<Efeito> efeitos) {
    }

    private final ConteudoService conteudos;

    public CatalogoDeItens(ConteudoService conteudos) {
        this.conteudos = conteudos;
    }

    /** Para pôr no inventário: só o que esta pessoa pode ver, e já com a base escolhida. */
    public Optional<Item> paraGanhar(String codigo, long usuarioId) {
        String[] partes = codigo.split(Item.SEPARADOR, 2);
        Optional<Item> achado = conteudos.item(partes[0], usuarioId);
        if (achado.isEmpty()) {
            return achado;
        }
        Item item = achado.get();
        if (item.magico() != null && !item.magico().variantes().isEmpty()) {
            throw new RegraVioladaException(List.of(item.nome() + " tem várias versões: escolha uma delas"));
        }
        if (partes.length == 1) {
            if (item.pedeBase()) {
                throw new RegraVioladaException(List.of("Escolha de que arma ou armadura é: " + item.nome()));
            }
            return achado;
        }
        return conteudos.item(partes[1], usuarioId).map(item::feitoDe);
    }

    /** Os itens que alguém já tem, pelo código: valem mesmo apagados ou fora da campanha. */
    public Map<String, Achado> emUso(Collection<String> codigos) {
        Set<String> todos = new LinkedHashSet<>();
        codigos.forEach(codigo -> todos.addAll(List.of(codigo.split(Item.SEPARADOR, 2))));
        Map<String, Conteudo> porCodigo = conteudos.emUso(TipoDeConteudo.ITEM, todos).stream()
                .collect(Collectors.toMap(Conteudo::getCodigo, Function.identity()));

        Map<String, Achado> achados = new HashMap<>();
        for (String codigo : codigos) {
            String[] partes = codigo.split(Item.SEPARADOR, 2);
            Conteudo conteudo = porCodigo.get(partes[0]);
            if (conteudo == null) {
                continue;
            }
            Item item = conteudos.paraRegra(conteudo, Item.class);
            if (partes.length == 2 && porCodigo.containsKey(partes[1])) {
                item = comBase(item, conteudos.paraRegra(porCodigo.get(partes[1]), Item.class));
            }
            achados.put(codigo, new Achado(item, conteudo.getEfeitos()));
        }
        return achados;
    }

    /** Quem criou o item pode ter tirado a base da lista depois: para quem já tem, ela continua valendo. */
    private static Item comBase(Item item, Item base) {
        return item.pedeBase() && item.magico().bases().contains(base.codigo()) ? item.feitoDe(base) : item;
    }
}
