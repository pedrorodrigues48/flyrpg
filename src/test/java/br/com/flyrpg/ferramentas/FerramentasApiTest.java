package br.com.flyrpg.ferramentas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import br.com.flyrpg.ferramentas.Geradores.Tipo;
import org.junit.jupiter.api.Test;

/** Tabelas e geradores: públicos, e o gerador só usa a fonte de dados do jogo. */
class FerramentasApiTest extends ApiTest {

    @Test
    void asTabelasSaoPublicas() throws Exception {
        api.perform(get("/api/compendio/tabelas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("cd"))
                .andExpect(jsonPath("$[0].linhas[2][1]").value("15"));
    }

    @Test
    void sorteiaComADadoViciado() throws Exception {
        dados.proximos(1, 1); // primeiro nome e primeiro sobrenome humanos
        api.perform(get("/api/compendio/geradores/NOME_HUMANO").param("quantidade", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Aldric da Colina"));
    }

    @Test
    void limitaAQuantidadeEListaOsTipos() throws Exception {
        api.perform(get("/api/compendio/geradores/GANCHO").param("quantidade", "99"))
                .andExpect(jsonPath("$.length()").value(10));
        api.perform(get("/api/compendio/geradores/GANCHO").param("quantidade", "0"))
                .andExpect(jsonPath("$.length()").value(1));
        api.perform(get("/api/compendio/geradores")).andExpect(jsonPath("$.length()").value(Tipo.values().length));
        api.perform(get("/api/compendio/geradores/DRAGAO")).andExpect(status().is4xxClientError());
    }

    @Test
    void osGanchosContraemAPreposicaoComOArtigo() {
        // Sorteios, em ordem: pedido 6 ("de"), lugar 8 ("o desfiladeiro das águias"), quem 1, complicação 1
        String gancho = Geradores.gerar(Tipo.GANCHO, new br.com.flyrpg.dados.FonteAleatoria() {
            private final int[] fila = {6, 8, 1, 1};
            private int i;

            @Override
            public int rolar(int faces) {
                return fila[i++];
            }
        });
        assertEquals("Um mercador assustado quer que alguém encontre os desaparecidos do desfiladeiro das águias, "
                + "mas alguém já chegou lá primeiro.", gancho);
    }

    @Test
    void ganchosNuncaTemPreposicaoSemContrair() {
        for (int i = 0; i < 400; i++) {
            String gancho = Geradores.gerar(Tipo.GANCHO, faces -> 1 + (int) (Math.random() * faces));
            assertFalse(gancho.matches(".*\\b(de|em) (o|a|os|as) .*"), gancho);
        }
    }

    @Test
    void todoGeradorProduzTextoDeVerdade() {
        for (Tipo tipo : Tipo.values()) {
            for (int i = 0; i < 50; i++) {
                String texto = Geradores.gerar(tipo, faces -> 1 + (int) (Math.random() * faces));
                assertFalse(texto.isBlank(), tipo.name());
                assertEquals(texto.strip(), texto);
            }
        }
    }
}
