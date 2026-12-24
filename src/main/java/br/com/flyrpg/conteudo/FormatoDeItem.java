package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** O peso fica guardado em libras; quem cria pode mandar "pesoEmQuilos" no lugar de "pesoEmLibras". */
@Component
public class FormatoDeItem implements FormatoDeConteudo {

    private final ConversorDeDados conversor;

    public FormatoDeItem(ConversorDeDados conversor) {
        this.conversor = conversor;
    }

    @Override
    public TipoDeConteudo tipo() {
        return TipoDeConteudo.ITEM;
    }

    @Override
    public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
        if (nome.length() > ItemNoInventario.TAMANHO_MAXIMO_DO_NOME) {
            throw new RegraVioladaException(List.of(
                    "O nome do item pode ter até " + ItemNoInventario.TAMANHO_MAXIMO_DO_NOME + " letras"));
        }
        Map<String, Object> completo = new LinkedHashMap<>(dados);
        if (completo.get("pesoEmLibras") == null && completo.get("pesoEmQuilos") instanceof Number quilos) {
            completo.put("pesoEmLibras", UnidadeDePeso.KG.paraLibras(quilos.doubleValue()));
        }
        if (completo.get("armadura") instanceof Map<?, ?> armadura && "ESCUDO".equals(armadura.get("tipo"))
                && armadura.get("caBase") == null) {
            completo.put("armadura", Map.of("tipo", "ESCUDO", "caBase", 2));
        }
        if (completo.get("arma") != null && completo.get("armadura") != null) {
            throw new RegraVioladaException(List.of("O item é uma arma ou uma armadura, não os dois"));
        }
        // Quem traz os dados de arma é arma, quem traz os de armadura é armadura; o resto é item comum
        completo.put("categoria", (completo.get("arma") != null ? CategoriaDeItem.ARMA
                : completo.get("armadura") != null ? CategoriaDeItem.ARMADURA : CategoriaDeItem.PROPRIO).name());
        return conversor.paraDados(conversor.paraRegra("item", nome, completo, Item.class));
    }

    @Override
    public Map<String, Object> mostrar(Map<String, Object> dados) {
        Map<String, Object> visao = new LinkedHashMap<>(dados);
        visao.put("pesoEmQuilos", UnidadeDePeso.KG.deLibras(((Number) dados.get("pesoEmLibras")).doubleValue()));
        return visao;
    }
}
