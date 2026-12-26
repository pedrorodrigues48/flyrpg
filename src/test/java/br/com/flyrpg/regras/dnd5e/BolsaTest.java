package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.Moeda.PC;
import static br.com.flyrpg.regras.dnd5e.Moeda.PE;
import static br.com.flyrpg.regras.dnd5e.Moeda.PL;
import static br.com.flyrpg.regras.dnd5e.Moeda.PO;
import static br.com.flyrpg.regras.dnd5e.Moeda.PP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;

import br.com.flyrpg.SrdDeTeste;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BolsaTest {

    private static Bolsa ouro(int po) {
        return Bolsa.VAZIA.adicionar(PO, po);
    }

    @Nested
    class ValorEPeso {

        @Test
        void cadaMoedaValeEmCobre() {
            assertEquals(1, PC.valorEmPc());
            assertEquals(10, PP.valorEmPc());
            assertEquals(50, PE.valorEmPc());
            assertEquals(100, PO.valorEmPc());
            assertEquals(1000, PL.valorEmPc());
        }

        @Test
        void valorDaBolsaInteira() {
            Bolsa bolsa = new Bolsa(5, 3, 1, 2, 1);

            assertEquals(5 + 30 + 50 + 200 + 1000, bolsa.valorEmPc());
        }

        @Test
        void cinquentaMoedasPesamUmaLibra() {
            assertEquals(1.0, ouro(50).pesoEmLibras());
            assertEquals(0.5, new Bolsa(10, 10, 0, 5, 0).pesoEmLibras());
            assertEquals(0.0, Bolsa.VAZIA.pesoEmLibras());
        }
    }

    @Nested
    class AdicionarERemover {

        @Test
        void adicionaSemMexerNasOutrasMoedas() {
            Bolsa bolsa = new Bolsa(1, 2, 3, 4, 5).adicionar(PP, 10);

            assertEquals(new Bolsa(1, 12, 3, 4, 5), bolsa);
        }

        @Test
        void removeOQueTem() {
            assertEquals(ouro(2), ouro(5).remover(PO, 3));
        }

        @Test
        void naoTiraMaisDoQueTem() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class, () -> ouro(3).remover(PO, 5));

            assertEquals(List.of("Só tem 3 PO, não dá pra tirar 5"), erro.erros());
        }

        @Test
        void quantidadeNegativaNaoEhAtalho() {
            assertThrows(IllegalArgumentException.class, () -> ouro(3).adicionar(PO, -1));
            assertThrows(IllegalArgumentException.class, () -> ouro(3).remover(PO, -1));
            assertThrows(IllegalArgumentException.class, () -> new Bolsa(-1, 0, 0, 0, 0));
        }
    }

    @Nested
    class Pagar {

        @Test
        void pagaComAMoedaDoPreco() {
            assertEquals(ouro(5), ouro(20).pagar(Preco.de(15, PO)));
        }

        @Test
        void usaAsMoedasMaioresPrimeiro() {
            Bolsa bolsa = new Bolsa(500, 0, 0, 5, 0);

            assertEquals(new Bolsa(500, 0, 0, 0, 0), bolsa.pagar(Preco.de(5, PO)));
        }

        @Test
        void completaComMoedasMenores() {
            Bolsa bolsa = new Bolsa(0, 10, 0, 1, 0);

            assertEquals(new Bolsa(0, 5, 0, 0, 0), bolsa.pagar(Preco.de(15, PP)));
        }

        @Test
        void quebraOuroERecebeTrocoEmPrata() {
            assertEquals(new Bolsa(0, 7, 0, 0, 0), ouro(1).pagar(Preco.de(3, PP)));
        }

        @Test
        void quebraPlatinaERecebeTrocoEmOuro() {
            Bolsa bolsa = Bolsa.VAZIA.adicionar(PL, 1);

            assertEquals(ouro(5), bolsa.pagar(Preco.de(5, PO)));
        }

        @Test
        void trocoQuebradoVemEmCobre() {
            Bolsa bolsa = Bolsa.VAZIA.adicionar(PP, 1);

            assertEquals(new Bolsa(7, 0, 0, 0, 0), bolsa.pagar(Preco.de(3, PC)));
        }

        @Test
        void electroTambemPaga() {
            Bolsa bolsa = Bolsa.VAZIA.adicionar(PE, 2);

            assertEquals(Bolsa.VAZIA, bolsa.pagar(Preco.de(1, PO)));
        }

        @Test
        void semDinheiroSuficienteNadaMuda() {
            Bolsa bolsa = new Bolsa(0, 5, 0, 1, 0);

            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> bolsa.pagar(Preco.de(2, PO)));

            assertEquals(List.of("Moedas insuficientes: o preço é 2 PO (200 PC) e a bolsa vale 150 PC"), erro.erros());
            assertEquals(new Bolsa(0, 5, 0, 1, 0), bolsa);
        }

        @Test
        void pagarNuncaSomeNemCriaDinheiro() {
            List<Bolsa> bolsas = List.of(new Bolsa(3, 7, 1, 2, 1), new Bolsa(0, 0, 0, 0, 3),
                    new Bolsa(99, 0, 0, 0, 0), new Bolsa(0, 1, 3, 0, 0));
            List<Preco> precos = List.of(Preco.de(1, PC), Preco.de(7, PP), Preco.de(1, PE),
                    Preco.de(2, PO), Preco.de(15, PO), Preco.de(99, PC));

            for (Bolsa bolsa : bolsas) {
                for (Preco preco : precos) {
                    if (preco.emPc() > bolsa.valorEmPc()) {
                        continue;
                    }
                    Bolsa depois = bolsa.pagar(preco);
                    assertEquals(bolsa.valorEmPc() - preco.emPc(), depois.valorEmPc(), bolsa + " pagando " + preco);
                }
            }
        }
    }

    @Test
    void divideMoedaPorMoedaEOQueSobraFicaDeFora() {
        Bolsa bau = new Bolsa(7, 0, 0, 100, 2);
        assertThat(bau.parteDe(3)).isEqualTo(new Bolsa(2, 0, 0, 33, 0));
        assertThat(bau.menos(bau.parteDe(3).vezes(3))).isEqualTo(new Bolsa(1, 0, 0, 1, 2));
        assertThatThrownBy(() -> bau.parteDe(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void tirarMoedasNaoDaTroco() {
        assertThatThrownBy(() -> new Bolsa(0, 0, 0, 10, 0).menos(new Bolsa(0, 1, 0, 0, 0)))
                .isInstanceOf(RegraVioladaException.class);
    }

    @Test
    void umValorViraOuroPrataECobre() {
        assertThat(Bolsa.comValor(757)).isEqualTo(new Bolsa(7, 5, 0, 7, 0));
        assertThat(Bolsa.comValor(757).escrita()).isEqualTo("7 pc, 5 pp, 7 po");
        assertThat(Bolsa.VAZIA.escrita()).isEmpty();
    }

    @Test
    void aLojaPagaUmaParteDoPreco() {
        Item espada = SrdDeTeste.regra("armas", "espada-longa", Item.class); // 15 PO
        assertThat(Revenda.paga(espada, 50)).isEqualTo(new Bolsa(0, 5, 0, 7, 0));
        assertThat(Revenda.paga(espada, 0)).isEqualTo(Bolsa.VAZIA);
        Item adagaVenenosa = SrdDeTeste.regra("itens-magicos", "adaga-venenosa", Item.class); // sem preço no SRD
        assertThat(Revenda.paga(adagaVenenosa, 50)).isEqualTo(Bolsa.VAZIA);
    }
}
