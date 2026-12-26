package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GeradorDeTesouroTest {

    private static final List<Item> CATALOGO = Stream.of("armas", "equipamentos", "itens-magicos")
            .flatMap(c -> SrdDeTeste.catalogo(c).stream()).map(e -> SrdDeTeste.regra(e, Item.class)).toList();

    private static GeradorDeTesouro comSemente(long semente) {
        Random sorte = new Random(semente);
        return new GeradorDeTesouro(CATALOGO, faces -> sorte.nextInt(faces) + 1);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 7, 100, 999, 1000, 5000, 100_000})
    void aSomaFechaSempreNoValorPedido(int valor) {
        for (int semente = 0; semente < 200; semente++) {
            var tesouro = comSemente(semente).gerar(new GeradorDeTesouro.Pedido(valor, true, 0, Set.of()));
            long emItens = tesouro.itens().stream().mapToLong(a -> (long) a.item().preco().emPc() * a.quantidade()).sum();
            assertThat(tesouro.moedas().valorEmPc() + emItens).isEqualTo(valor * 100L);
        }
    }

    @Test
    void soMoedasQuandoOMestreNaoQuerObjetos() {
        var tesouro = comSemente(1).gerar(new GeradorDeTesouro.Pedido(250, false, 0, Set.of()));
        assertThat(tesouro.itens()).isEmpty();
        assertThat(tesouro.moedas().valorEmPc()).isEqualTo(25_000);
    }

    @Test
    void oItemMagicoSaiDaRaridadePedidaEProntoParaOInventario() {
        for (int semente = 0; semente < 300; semente++) {
            var tesouro = comSemente(semente).gerar(new GeradorDeTesouro.Pedido(0, true, 5,
                    Set.of(ItemMagico.Raridade.INCOMUM, ItemMagico.Raridade.RARO)));
            assertThat(tesouro.moedas()).isEqualTo(Bolsa.VAZIA);
            assertThat(tesouro.itens().stream().mapToInt(GeradorDeTesouro.Achado::quantidade).sum()).isEqualTo(5);
            assertThat(tesouro.itens()).allSatisfy(a -> {
                assertThat(a.item().magico().raridade()).isIn(ItemMagico.Raridade.INCOMUM, ItemMagico.Raridade.RARO);
                assertThat(a.item().pedeBase()).isFalse();
                assertThat(a.item().magico().variantes()).isEmpty();
            });
        }
    }

    @Test
    void naoApareceCarrocaNemNavioNemPacote() {
        for (int semente = 0; semente < 300; semente++) {
            assertThat(comSemente(semente).gerar(new GeradorDeTesouro.Pedido(20_000, true, 0, Set.of())).itens())
                    .noneMatch(a -> Set.of(GrupoDeItem.MONTARIA, GrupoDeItem.VEICULO, GrupoDeItem.EMBARCACAO,
                            GrupoDeItem.PACOTE).contains(a.item().grupo()));
        }
    }

    @Test
    void recusaPedidoSemSentido() {
        assertThatThrownBy(() -> new GeradorDeTesouro.Pedido(0, true, 0, Set.of())).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> new GeradorDeTesouro.Pedido(-1, true, 0, Set.of())).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> new GeradorDeTesouro.Pedido(10, true, 6, Set.of())).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> new GeradorDeTesouro.Pedido(10, true, 1, Set.of())).hasMessageContaining("raridade");
    }
}
