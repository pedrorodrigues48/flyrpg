package br.com.flyrpg.inventario;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Vestir, sintonizar, escolher a base e abrir pacotes, pela API. */
class ItensEmUsoApiTest extends ApiTest {

    String pedro;
    long thorin;
    String inventario;
    String ficha;

    @BeforeEach
    void criarThorin() throws Exception {
        pedro = novoJogador("Pedro");
        thorin = criarPersonagem(pedro, THORIN);
        inventario = "/api/personagens/" + thorin + "/inventario";
        ficha = "/api/personagens/" + thorin + "/ficha";
    }

    ResultActions ganhar(String codigo) throws Exception {
        return postar(inventario + "/itens", pedro, "{ \"codigo\": \"" + codigo + "\" }");
    }

    ResultActions usar(String codigo, boolean emUso, boolean sintonizado) throws Exception {
        return trocar(inventario + "/itens/" + codigo + "/uso", pedro,
                "{ \"emUso\": " + emUso + ", \"sintonizado\": " + sintonizado + " }");
    }

    @Test
    void sintonizarOAnelMudaAFichaETirarDevolve() throws Exception {
        ganhar("anel-da-protecao").andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].usavel").value(true))
                .andExpect(jsonPath("$.itens[0].magico.raridade").value("RARO"))
                .andExpect(jsonPath("$.itens[0].descricao", containsString("CA")));

        usar("anel-da-protecao", false, true).andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].vestido").value(true))
                .andExpect(jsonPath("$.sintonias.usadas").value(1))
                .andExpect(jsonPath("$.sintonias.maximo").value(3));
        buscar(ficha, pedro).andExpect(jsonPath("$.ficha.classeDeArmadura").value(11))
                .andExpect(jsonPath("$.ficha.salvaguardas.DESTREZA.valor").value(1));

        // Tirado do dedo, continua sintonizado, mas não protege
        usar("anel-da-protecao", false, true).andExpect(jsonPath("$.itens[0].vestido").value(false));
        buscar(ficha, pedro).andExpect(jsonPath("$.ficha.classeDeArmadura").value(10));
    }

    @Test
    void aQuartaSintoniaEhRecusada() throws Exception {
        for (String codigo : new String[] {"anel-da-protecao", "manto-da-protecao", "amuleto-da-saude"}) {
            ganhar(codigo);
            usar(codigo, true, true).andExpect(status().isOk());
        }
        ganhar("manoplas-da-forca-do-ogro");

        usar("manoplas-da-forca-do-ogro", true, true).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]", containsString("3 itens")));
    }

    @Test
    void aArmaMagicaPedeABaseEEntraNosAtaques() throws Exception {
        ganhar("arma-1").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Escolha de que arma ou armadura é: Arma +1"));
        ganhar("arma-1:cota-de-malha").andExpect(status().isUnprocessableContent());
        ganhar("arma-1:espada-longa").andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].nome").value("Espada longa +1"))
                .andExpect(jsonPath("$.itens[0].categoria").value("ARMA"));

        // FOR 15 (+2), proficiência +2, arma +1
        buscar("/api/personagens/" + thorin + "/ataques", pedro)
                .andExpect(jsonPath("$.ataques[0].nome").value("Espada longa +1"))
                .andExpect(jsonPath("$.ataques[0].proficiente").value(true))
                .andExpect(jsonPath("$.ataques[0].formas[0].bonus").value(5))
                .andExpect(jsonPath("$.ataques[0].formas[0].dano").value("1d8+3"));
    }

    @Test
    void aFamiliaDeItensNaoEntraSoAsVersoes() throws Exception {
        String familia = banco.queryForObject("""
                select codigo from conteudo
                 where tipo = 'ITEM' and jsonb_array_length(dados->'magico'->'variantes') > 0 limit 1
                """, String.class);

        ganhar(familia).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]", containsString("escolha uma delas")));
    }

    @Test
    void largarOAmuletoNaoDeixaOPvAcimaDoMaximo() throws Exception {
        // CON 16 (+3) vira 19 (+4): 14 → 15 PV
        ganhar("amuleto-da-saude");
        usar("amuleto-da-saude", true, true);
        buscar(ficha, pedro).andExpect(jsonPath("$.ficha.pvMaximo").value(15));
        banco.update("update personagem_dnd5e set pv_atual = 15 where personagem_id = ?", thorin);

        apagar(inventario + "/itens/amuleto-da-saude", pedro).andExpect(status().isOk());

        buscar("/api/personagens/" + thorin + "/estado", pedro).andExpect(jsonPath("$.pv.atual").value(14));
    }

    @Test
    void abrirOPacoteTrocaElePeloQueTemDentro() throws Exception {
        String pacote = "pacote-de-aventureiro";
        ganhar(pacote).andExpect(jsonPath("$.itens[0].pacote").value(true));

        postar(inventario + "/itens/" + pacote + "/abrir", pedro, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[*].codigo", hasItem("mochila")))
                .andExpect(jsonPath("$.itens[*].codigo", org.hamcrest.Matchers.not(hasItem(pacote))));
        ganhar("mochila");
        postar(inventario + "/itens/mochila/abrir", pedro, "{}").andExpect(status().isUnprocessableContent());
    }

    @Test
    void oItemCriadoComEfeitoFuncionaEContinuaValendoDepoisDeApagado() throws Exception {
        ResultActions criado = postar("/api/conteudos?tipo=ITEM", pedro, """
                { "nome": "Elmo do Tio", "dados": { "pesoEmLibras": 2, "descricao": "Amassado.",
                    "magico": { "tipo": "MARAVILHOSO", "raridade": "INCOMUM", "sintonia": {} } },
                  "efeitos": [ { "tipo": "CA", "valor": 2 } ] }
                """).andExpect(status().isCreated());
        Integer id = ler(criado, "$.id");
        ganhar("proprio-elmo-do-tio").andExpect(status().isOk());
        usar("proprio-elmo-do-tio", true, true).andExpect(status().isOk());

        apagar("/api/conteudos/" + id, pedro).andExpect(status().is2xxSuccessful());

        buscar(ficha, pedro).andExpect(jsonPath("$.ficha.classeDeArmadura").value(12));
        buscar(inventario, pedro).andExpect(jsonPath("$.itens[0].descricao").value("Amassado."));
        ganhar("proprio-elmo-do-tio").andExpect(status().isUnprocessableContent()); // pegar outro, não
    }

    @Test
    void oItemDosOutrosNaoExisteParaMim() throws Exception {
        String ana = novoJogador("Ana");
        Integer id = ler(postar("/api/conteudos?tipo=ITEM", ana, """
                { "nome": "Anel da Ana", "dados": { "pesoEmLibras": 0 }, "efeitos": [ { "tipo": "CA", "valor": 1 } ] }
                """), "$.id");

        buscar("/api/conteudos/" + id, pedro).andExpect(status().isNotFound());
        ganhar("proprio-anel-da-ana").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Item não existe no catálogo: proprio-anel-da-ana"));
        trocar(inventario + "/itens/corda/uso", ana, "{ \"emUso\": true }").andExpect(status().isForbidden());
    }

    @Test
    void oEscudoCriadoSomaDoisEOExtraVemDoEfeito() throws Exception {
        postar("/api/conteudos?tipo=ITEM", pedro, """
                { "nome": "Tampa de Barril", "dados": { "pesoEmLibras": 6, "armadura": { "tipo": "ESCUDO" } },
                  "efeitos": [ { "tipo": "CA", "valor": 1 } ] }
                """).andExpect(status().isCreated());
        ganhar("proprio-tampa-de-barril");
        usar("proprio-tampa-de-barril", true, false).andExpect(jsonPath("$.escudo").value(true));

        buscar(ficha, pedro).andExpect(jsonPath("$.ficha.classeDeArmadura").value(13));
    }

    @Test
    void aArmaduraCriadaVesteComoAsOutras() throws Exception {
        postar("/api/conteudos?tipo=ITEM", pedro, """
                { "nome": "Couro de Bulette", "dados": { "pesoEmLibras": 40,
                    "armadura": { "tipo": "MEDIA", "caBase": 16, "forcaMinima": 0, "desvantagemEmFurtividade": true } } }
                """).andExpect(status().isCreated());
        ganhar("proprio-couro-de-bulette").andExpect(jsonPath("$.itens[0].categoria").value("ARMADURA"));
        usar("proprio-couro-de-bulette", true, false).andExpect(jsonPath("$.armaduraVestida").value("proprio-couro-de-bulette"));

        buscar(ficha, pedro).andExpect(jsonPath("$.ficha.classeDeArmadura").value(16))
                .andExpect(jsonPath("$.ficha.desvantagemEmFurtividade").value(true));
    }
}
