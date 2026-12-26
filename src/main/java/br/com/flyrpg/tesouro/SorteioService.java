package br.com.flyrpg.tesouro;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.regras.dnd5e.GeradorDeTesouro;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.tesouro.dto.PedidoDeSorteio;
import br.com.flyrpg.tesouro.dto.SorteioDto;
import br.com.flyrpg.regras.Sistema;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sorteia uma sugestão de tesouro com o catálogo do SRD. */
@Service
public class SorteioService {

    private final CampanhaService campanhas;
    private final ConteudoService conteudos;
    private final FonteAleatoria fonte;

    public SorteioService(CampanhaService campanhas, ConteudoService conteudos, FonteAleatoria fonte) {
        this.campanhas = campanhas;
        this.conteudos = conteudos;
        this.fonte = fonte;
    }

    @Transactional(readOnly = true)
    public SorteioDto sortear(long campanhaId, long usuarioId, PedidoDeSorteio pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        var regras = new GeradorDeTesouro.Pedido(pedido.valorEmPo(), pedido.objetos(), pedido.magicos(), pedido.raridades());
        List<Item> catalogo = conteudos.doSrd(TipoDeConteudo.ITEM).stream()
                .map(c -> conteudos.paraRegra(c, Item.class)).toList();
        return SorteioDto.de(new GeradorDeTesouro(catalogo, fonte).gerar(regras));
    }
}
