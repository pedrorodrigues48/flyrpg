package br.com.flyrpg.inventario;

import br.com.flyrpg.personagem.FonteDoEquipamento;
import br.com.flyrpg.regras.dnd5e.Equipamento;
import br.com.flyrpg.regras.dnd5e.Equipamento.Peca;
import br.com.flyrpg.regras.dnd5e.Item;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Junta as linhas do inventário com o que cada item faz. */
@Component
public class ItensDoPersonagem implements FonteDoEquipamento {

    private final ItemGuardadoRepository itens;
    private final CatalogoDeItens catalogo;

    public ItensDoPersonagem(ItemGuardadoRepository itens, CatalogoDeItens catalogo) {
        this.itens = itens;
        this.catalogo = catalogo;
    }

    @Override
    public Equipamento.Vestido vestidoPor(long personagemId) {
        List<ItemGuardado> emUso = itens.findByPersonagemIdAndEmUsoTrueOrderByIdAsc(personagemId);
        return emUso.isEmpty() ? Equipamento.Vestido.NADA : Equipamento.vestido(pecas(emUso));
    }

    /** Tudo o que ele carrega, em uso ou não. */
    public List<Peca> pecas(long personagemId) {
        return pecas(itens.findByPersonagemIdOrderByIdAsc(personagemId));
    }

    private List<Peca> pecas(List<ItemGuardado> guardados) {
        Map<String, CatalogoDeItens.Achado> achados = catalogo.emUso(guardados.stream().map(ItemGuardado::getCodigo).toList());
        return guardados.stream().map(guardado -> {
            CatalogoDeItens.Achado achado = achados.get(guardado.getCodigo());
            // O código é o da linha: é por ele que a peça volta para o banco
            Item item = achado == null || !achado.item().codigo().equals(guardado.getCodigo())
                    ? guardado.semCatalogo() : achado.item();
            return new Peca(item, achado == null ? List.of() : achado.efeitos(), guardado.isEmUso(), guardado.isSintonizado());
        }).toList();
    }
}
