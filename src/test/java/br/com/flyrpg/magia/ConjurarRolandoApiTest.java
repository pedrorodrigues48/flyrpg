package br.com.flyrpg.magia;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Elara: INT 16 (+3), CD 13 e ataque +5 no nível 1. Conjurar já rola tudo. */
class ConjurarRolandoApiTest extends ApiTest {

    private static final String FAGULHA = """
            { "nome": "Fagulha da Vó Zilda", "fonte": "Caderno da mesa",
              "dados": { "circulo": 1, "escola": "EVOCACAO", "classes": ["mago"], "descricao": "Uma fagulha salta.",
                         "tempo": "1 ação", "alcance": "9 m", "duracao": "Instantânea", "componentes": "V",
                         "salvaguarda": { "atributo": "DESTREZA", "aoPassar": "METADE" },
                         "rolagens": [{ "dados": "2d6", "aMais": "1d6", "tipo": "FOGO" }] } }
            """;

    private String pedro;
    private long elara;
    private String magias;

    @BeforeEach
    void criarElara() throws Exception {
        pedro = novoJogador("Pedro");
        elara = criarPersonagem(pedro, ELARA);
        magias = "/api/personagens/" + elara + "/magias";
    }

    private ResultActions escolher(String truques, String daLista) throws Exception {
        return trocar(magias, pedro, "{ \"truques\": [" + truques + "], \"magias\": [" + daLista + "] }");
    }

    private ResultActions conjurar(String magia, int circulo) throws Exception {
        return postar(magias + "/conjuracoes", pedro, "{ \"magia\": \"%s\", \"circulo\": %d }".formatted(magia, circulo));
    }

    /** Sobe a Elara direto no banco: aqui o assunto é a magia, não a subida de nível. */
    private void nivel(int nivel) {
        banco.update("update personagem_dnd5e set nivel = ? where personagem_id = ?", nivel, elara);
    }

    @Test
    void raioDeFogoRolaOAtaqueEODano() throws Exception {
        escolher("\"raio-de-fogo\"", "").andExpect(status().isOk());
        dados.proximos(12, 7);

        conjurar("raio-de-fogo", 0).andExpect(status().isOk())
                .andExpect(jsonPath("$.rolada.cd").value(nullValue()))
                .andExpect(jsonPath("$.rolada.golpes[0].ataque.total").value(17))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].total").value(7))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].tipo").value("FOGO"))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].metade").value(nullValue()));
        buscar("/api/rolagens", pedro)
                .andExpect(jsonPath("$[*].descricao", contains("Dano: Raio de Fogo", "Ataque: Raio de Fogo")));
    }

    @Test
    void oTruqueCresceNoNivel5EOCriticoDobraOsDados() throws Exception {
        nivel(5);
        escolher("\"raio-de-fogo\"", "");
        dados.proximos(20, 1, 2, 3, 4);

        conjurar("raio-de-fogo", 0)
                .andExpect(jsonPath("$.rolada.golpes[0].critico").value(true))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].rolagem.expressao").value("4d10"))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].total").value(10));

        dados.proximos(1);
        conjurar("raio-de-fogo", 0).andExpect(jsonPath("$.rolada.golpes[0].valores", hasSize(0)));
    }

    @Test
    void maosFlamejantesMostraACdEAMetade() throws Exception {
        escolher("", "\"maos-flamejantes\"");
        dados.proximos(3, 4, 6);

        conjurar("maos-flamejantes", 1)
                .andExpect(jsonPath("$.rolada.cd").value(13))
                .andExpect(jsonPath("$.rolada.salvaguarda.atributo").value("DESTREZA"))
                .andExpect(jsonPath("$.rolada.golpes[0].ataque").value(nullValue()))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].total").value(13))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].metade").value(6));
    }

    @Test
    void numEspacoMaiorRolaMaisDados() throws Exception {
        nivel(5);
        escolher("", "\"misseis-magicos\", \"raio-ardente\"").andExpect(status().isOk())
                .andExpect(jsonPath("$.magias[0].formas[*].rolagens[0].dados", contains("3d4+3", "4d4+4", "5d4+5")))
                .andExpect(jsonPath("$.magias[1].formas[*].vezes", contains(3, 4)));

        dados.proximos(1, 2, 3, 4, 1);
        conjurar("misseis-magicos", 3).andExpect(jsonPath("$.rolada.golpes[0].valores[0].total").value(16));

        dados.proximos(10, 3, 3, 1, 10, 6, 6, 10, 1, 1); // o segundo raio tira 1 natural: não rola dano
        conjurar("raio-ardente", 3).andExpect(jsonPath("$.rolada.golpes", hasSize(4)))
                .andExpect(jsonPath("$.rolada.golpes[*].valores[*].total", contains(6, 12, 2)));
    }

    @Test
    void magiaQueSoRolaDepoisNaoRolaAoConjurarMasDaParaRolarSemGastarEspaco() throws Exception {
        nivel(5);
        escolher("", "\"esfera-flamejante\"").andExpect(status().isOk());

        conjurar("esfera-flamejante", 2).andExpect(status().isOk()).andExpect(jsonPath("$.rolada").value(nullValue()));

        dados.proximos(2, 3, 4);
        postar(magias + "/esfera-flamejante/rolagens", pedro, "{ \"circulo\": 3 }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.golpes[0].valores[0].total").value(9));
        buscar(magias, pedro).andExpect(jsonPath("$.espacos[1].disponiveis").value(2))
                .andExpect(jsonPath("$.espacos[2].disponiveis").value(2));

        postar(magias + "/esfera-flamejante/rolagens", pedro, "{ \"circulo\": 9 }")
                .andExpect(status().isUnprocessableContent());
        postar(magias + "/bola-de-fogo/rolagens", pedro, "{ \"circulo\": 3 }").andExpect(status().isNotFound());
    }

    @Test
    void incapacitadoNaoConjura() throws Exception {
        escolher("\"raio-de-fogo\"", "");
        postar("/api/personagens/" + elara + "/estado/condicoes", pedro, "{ \"condicao\": \"ATORDOADO\" }");

        conjurar("raio-de-fogo", 0).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Quem está incapacitado não pode conjurar"));
    }

    // ---------- Magia criada ----------

    @Test
    void aMagiaCriadaEntraNaListaEConjuraComoASDoSrd() throws Exception {
        postar("/api/conteudos?tipo=MAGIA", pedro, FAGULHA).andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("proprio-fagulha-da-vo-zilda"))
                .andExpect(jsonPath("$.origem").value("MEU"));
        escolher("", "\"proprio-fagulha-da-vo-zilda\"").andExpect(status().isOk());
        dados.proximos(5, 4);

        conjurar("proprio-fagulha-da-vo-zilda", 1)
                .andExpect(jsonPath("$.rolada.cd").value(13))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].total").value(9))
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].metade").value(4));
    }

    @Test
    void quemNaoPodeVerAMagiaNaoAprende() throws Exception {
        String ana = novoJogador("Ana");
        int id = ler(postar("/api/conteudos?tipo=MAGIA", ana, FAGULHA), "$.id");

        buscar("/api/conteudos/" + id, pedro).andExpect(status().isNotFound());
        escolher("", "\"proprio-fagulha-da-vo-zilda\"").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Magia não existe: proprio-fagulha-da-vo-zilda"));
    }

    @Test
    void apagarAMagiaNaoQuebraQuemJaSabe() throws Exception {
        int id = ler(postar("/api/conteudos?tipo=MAGIA", pedro, FAGULHA), "$.id");
        escolher("", "\"proprio-fagulha-da-vo-zilda\"");

        apagar("/api/conteudos/" + id, pedro).andExpect(status().isNoContent());

        buscar(magias, pedro).andExpect(jsonPath("$.magias[*].nome", hasItem("Fagulha da Vó Zilda")));
        conjurar("proprio-fagulha-da-vo-zilda", 1).andExpect(status().isOk());
        escolher("\"luz\"", "\"proprio-fagulha-da-vo-zilda\"").andExpect(status().isOk());
    }

    @Test
    void sairDaCampanhaNaoTiraAMagiaDeQuemJaSabe() throws Exception {
        String ana = novoJogador("Ana");
        ResultActions campanha = postar("/api/campanhas", ana, "{ \"nome\": \"A Mina Perdida\" }");
        postar("/api/convites/" + ler(campanha, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
        int magia = ler(postar("/api/conteudos?tipo=MAGIA", ana, FAGULHA), "$.id");
        banco.update("insert into conteudo_na_campanha (conteudo_id, campanha_id, situacao) values (?, ?, 'APROVADO')",
                magia, (int) ler(campanha, "$.id"));
        escolher("", "\"proprio-fagulha-da-vo-zilda\"").andExpect(status().isOk());

        long membro = banco.queryForObject("select id from membro_campanha where papel = 'JOGADOR'", Long.class);
        apagar("/api/campanhas/" + ler(campanha, "$.id") + "/membros/" + membro, pedro).andExpect(status().isNoContent());

        buscar("/api/conteudos/" + magia, pedro).andExpect(status().isNotFound());
        conjurar("proprio-fagulha-da-vo-zilda", 1).andExpect(status().isOk());
        escolher("\"luz\"", "\"proprio-fagulha-da-vo-zilda\"").andExpect(status().isOk());
        // Mas quem tira da ficha não aprende de novo: não é mais da mesa dele
        escolher("", "").andExpect(status().isOk());
        escolher("", "\"proprio-fagulha-da-vo-zilda\"").andExpect(status().isUnprocessableContent());
    }

    @Test
    void aMagiaMalFeitaVoltaComTudoOQueFalta() throws Exception {
        postar("/api/conteudos?tipo=MAGIA", pedro, """
                { "nome": "Vazia", "dados": { "circulo": 1, "classes": ["guerreiro"] } }
                """).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItem("Escolha a escola da magia")))
                .andExpect(jsonPath("$.erros", hasItem("Só classes que conjuram podem aprender magias")));
        postar("/api/conteudos?tipo=MAGIA", pedro, FAGULHA.replace("2d6", "muito"))
                .andExpect(status().isUnprocessableContent());
    }
}
