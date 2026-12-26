package br.com.flyrpg.inventario;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemMagico.Cargas;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Gastar, ajustar e recarregar as cargas. Duas varinhas iguais são uma linha só, com as cargas das duas somadas. */
@Component
public class CargasDosItens {

    private final ItemGuardadoRepository itens;
    private final CatalogoDeItens catalogo;
    private final RolagemService rolagens;

    public CargasDosItens(ItemGuardadoRepository itens, CatalogoDeItens catalogo, RolagemService rolagens) {
        this.itens = itens;
        this.catalogo = catalogo;
        this.rolagens = rolagens;
    }

    /** @param restantes com quantas o item fica: é a pessoa quem conta, gastando ou acertando */
    void mudar(PersonagemDnd5e personagem, String codigo, int restantes) {
        ItemGuardado item = itens.findByPersonagemIdOrderByIdAsc(personagem.getId()).stream()
                .filter(i -> i.getCodigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Esse item não está no inventário"));
        Cargas cargas = daRegra(catalogo.emUso(List.of(codigo)).get(codigo));
        if (cargas == null) {
            throw new RegraVioladaException(List.of("Esse item não tem cargas"));
        }
        int total = cargas.total() * item.getQuantidade();
        if (restantes < 0 || restantes > total) {
            throw new RegraVioladaException(List.of(restantes < 0 ? "Não tem cargas suficientes" : "O máximo são " + total + " cargas"));
        }
        item.gastarCargas(total - restantes, total);
    }

    /** O amanhecer do descanso longo: cada item rola as cargas que volta a ter. */
    public void amanhecer(PersonagemDnd5e personagem) {
        List<ItemGuardado> gastos = itens.findByPersonagemIdOrderByIdAsc(personagem.getId()).stream()
                .filter(i -> i.getCargasGastas() > 0).toList();
        if (gastos.isEmpty()) {
            return;
        }
        Map<String, CatalogoDeItens.Achado> achados = catalogo.emUso(gastos.stream().map(ItemGuardado::getCodigo).toList());
        for (ItemGuardado gasto : gastos) {
            CatalogoDeItens.Achado achado = achados.get(gasto.getCodigo());
            Cargas cargas = daRegra(achado);
            if (cargas != null && cargas.recarga() != null) {
                int voltam = cargas.recarga().equals(Cargas.TODAS) ? gasto.getCargasGastas()
                        : rolar(personagem, achado.item(), cargas.recarga(), gasto.getQuantidade());
                gasto.gastarCargas(gasto.getCargasGastas() - voltam, cargas.total() * gasto.getQuantidade());
            }
        }
    }

    private int rolar(PersonagemDnd5e personagem, Item item, String recarga, int quantos) {
        if (Dano.fixo(recarga)) {
            return Integer.parseInt(recarga) * quantos;
        }
        return rolagens.rolar(personagem.getDonoId(), personagem.getId(), "Recarga: " + item.nome(),
                ExpressaoDeDados.ler(recarga).vezes(quantos).toString(), Modo.NORMAL).total();
    }

    private static Cargas daRegra(CatalogoDeItens.Achado achado) {
        return achado == null || achado.item().magico() == null ? null : achado.item().magico().cargas();
    }
}
