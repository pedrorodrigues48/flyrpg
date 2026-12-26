package br.com.flyrpg.conteudo;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** O jogador pede, o mestre aprova, e só então a mesa vê. */
class LiberacaoApiTest extends ApiTest {

    private static final String LANTERNA = """
            { "nome": "Lanterna", "dados": { "pesoEmQuilos": 1 } }
            """;
    private static final String SAPO = """
            { "nome": "Sapo", "dados": { "tamanho": "Pequeno", "tipo": "Fera", "classeDeArmadura": 11, "pv": 5,
              "deslocamento": 20, "atributos": { "forca": 8, "destreza": 12, "constituicao": 10, "inteligencia": 3,
              "sabedoria": 8, "carisma": 5 }, "nd": "0" } }
            """;

    private String ana;
    private String pedro;
    private String bia;
    private String caio;
    private long campanha;

    /** Ana mestra para Pedro e Bia; Caio não é da mesa. */
    @BeforeEach
    void mesa() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
        caio = novoJogador("Caio");
        var criada = postar("/api/campanhas", ana, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = id(criada);
        String convite = "/api/convites/" + ler(criada, "$.codigoDeConvite");
        postar(convite, pedro, "{}").andExpect(status().isOk());
        postar(convite, bia, "{}").andExpect(status().isOk());
    }

    private static long id(ResultActions resposta) throws Exception {
        return ((Integer) ler(resposta, "$.id")).longValue();
    }

    private long criar(String token, String tipo, String json) throws Exception {
        return id(postar("/api/conteudos?tipo=" + tipo, token, json).andExpect(status().isCreated()));
    }

    private String daMesa(long conteudo) {
        return "/api/campanhas/" + campanha + "/conteudos/" + conteudo;
    }

    private ResultActions pedir(String token, long conteudo) throws Exception {
        return trocar("/api/conteudos/" + conteudo + "/campanhas/" + campanha, token, "{}");
    }

    private void ve(String token, long conteudo, boolean ve) throws Exception {
        buscar("/api/conteudos/" + conteudo, token).andExpect(ve ? status().isOk() : status().isNotFound());
    }

    @Test
    void oPedidoDoJogadorSoApareceParaAMesaDepoisDeAprovado() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        buscar("/api/conteudos/" + lanterna + "/campanhas", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].campanha").value("A Mina Perdida"))
                .andExpect(jsonPath("$[0].souMestre").value(false))
                .andExpect(jsonPath("$[0].situacao").value(nullValue()));

        pedir(pedro, lanterna).andExpect(status().isOk()).andExpect(jsonPath("$[0].situacao").value("PENDENTE"));
        ve(bia, lanterna, false);
        // Nem o mestre usa antes de aprovar: ele lê o pedido na lista dele
        ve(ana, lanterna, false);
        buscar("/api/campanhas/" + campanha + "/conteudos", ana).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].dono").value("Pedro"))
                .andExpect(jsonPath("$[0].situacao").value("PENDENTE"))
                .andExpect(jsonPath("$[0].conteudo.nome").value("Lanterna"))
                .andExpect(jsonPath("$[0].conteudo.dados.pesoEmQuilos").value(1.0));

        trocar(daMesa(lanterna), ana, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$[0].situacao").value("APROVADO"));
        ve(bia, lanterna, true);
        ve(ana, lanterna, true);
        ve(caio, lanterna, false);
        buscar("/api/conteudos?tipo=ITEM", bia)
                .andExpect(jsonPath("$[?(@.nome == 'Lanterna')].origem").value("CAMPANHA"));
    }

    @Test
    void pedirDeNovoNaoDesfazAAprovacao() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        pedir(pedro, lanterna);
        pedir(pedro, lanterna).andExpect(jsonPath("$[0].situacao").value("PENDENTE"));
        trocar(daMesa(lanterna), ana, "{}").andExpect(status().isOk());

        pedir(pedro, lanterna).andExpect(jsonPath("$[0].situacao").value("APROVADO"));
    }

    @Test
    void oMestreLiberaDireto() throws Exception {
        long lanterna = criar(ana, "ITEM", LANTERNA);

        pedir(ana, lanterna).andExpect(jsonPath("$[0].souMestre").value(true))
                .andExpect(jsonPath("$[0].situacao").value("APROVADO"));

        ve(pedro, lanterna, true);
    }

    @Test
    void soOMestreDecideEVeOsPedidos() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        pedir(pedro, lanterna);
        String lista = "/api/campanhas/" + campanha + "/conteudos";

        for (String outro : new String[] {pedro, bia, caio}) {
            buscar(lista, outro).andExpect(status().isForbidden());
            trocar(daMesa(lanterna), outro, "{}").andExpect(status().isForbidden());
            apagar(daMesa(lanterna), outro).andExpect(status().isForbidden());
        }
        ve(bia, lanterna, false);
    }

    @Test
    void soODonoPedeESoParaCampanhaDele() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);

        pedir(bia, lanterna).andExpect(status().isNotFound());
        buscar("/api/conteudos/" + lanterna + "/campanhas", bia).andExpect(status().isNotFound());
        long deCaio = criar(caio, "ITEM", LANTERNA);
        pedir(caio, deCaio).andExpect(status().isForbidden());

        pedir(pedro, lanterna);
        trocar(daMesa(lanterna), ana, "{}").andExpect(status().isOk());
        apagar("/api/conteudos/" + lanterna + "/campanhas/" + campanha, bia).andExpect(status().isForbidden());
        ve(bia, lanterna, true);
    }

    @Test
    void oMestreNaoAprovaOQueNinguemPediu() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);

        trocar(daMesa(lanterna), ana, "{}").andExpect(status().isNotFound());
        apagar(daMesa(lanterna), ana).andExpect(status().isNotFound());
        ve(ana, lanterna, false);
    }

    @Test
    void recusarOuRetirarEscondeDaMesaEQuemJaUsaContinua() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        pedir(pedro, lanterna);
        trocar(daMesa(lanterna), ana, "{}").andExpect(status().isOk());
        String elara = "/api/personagens/" + criarPersonagem(bia, ELARA) + "/inventario";
        postar(elara + "/itens", bia, "{ \"codigo\": \"proprio-lanterna\" }").andExpect(status().is2xxSuccessful());

        apagar(daMesa(lanterna), ana).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));

        ve(bia, lanterna, false);
        ve(pedro, lanterna, true);
        buscar(elara, bia).andExpect(status().isOk()).andExpect(jsonPath("$.itens[*].nome", hasItem("Lanterna")));

        pedir(pedro, lanterna).andExpect(jsonPath("$[0].situacao").value("PENDENTE"));
        apagar("/api/conteudos/" + lanterna + "/campanhas/" + campanha, pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].situacao").value(nullValue()));
    }

    @Test
    void oMonstroAprovadoVaiParaOBestiarioESoOMestreVe() throws Exception {
        long sapo = criar(pedro, "MONSTRO", SAPO);
        pedir(pedro, sapo);
        String bestiario = "/api/campanhas/" + campanha + "/monstros";
        buscar(bestiario, ana).andExpect(jsonPath("$[*].nome", not(hasItem("Sapo"))));

        trocar(daMesa(sapo), ana, "{}").andExpect(status().isOk());

        buscar(bestiario, ana).andExpect(jsonPath("$[*].nome", hasItem("Sapo")));
        ve(bia, sapo, false);
    }

    @Test
    void quemSaiDaCampanhaLevaOQueLiberou() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        pedir(pedro, lanterna);
        trocar(daMesa(lanterna), ana, "{}").andExpect(status().isOk());
        long daAna = criar(ana, "ITEM", LANTERNA.replace("Lanterna", "Corda da Ana"));
        pedir(ana, daAna);
        Integer membro = banco.queryForObject("""
                select m.id from membro_campanha m join usuario u on u.id = m.usuario_id
                 where m.campanha_id = ? and u.nome = 'Pedro'""", Integer.class, campanha);

        apagar("/api/campanhas/" + campanha + "/membros/" + membro, pedro).andExpect(status().is2xxSuccessful());

        ve(bia, lanterna, false);
        ve(bia, daAna, true);
        buscar("/api/campanhas/" + campanha + "/conteudos", ana)
                .andExpect(jsonPath("$[*].conteudo.nome", contains("Corda da Ana")));
    }

    @Test
    void oQueODonoApagouSomeDaListaDoMestre() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        pedir(pedro, lanterna);

        apagar("/api/conteudos/" + lanterna, pedro).andExpect(status().isNoContent());

        buscar("/api/campanhas/" + campanha + "/conteudos", ana).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void oMestreVeOQueMudouDepoisDeAprovarEPodeManter() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        pedir(pedro, lanterna);
        // Mudar antes de aprovar não é aviso: ele aprova o que está lendo
        trocar("/api/conteudos/" + lanterna, pedro, LANTERNA.replace("1 }", "2 }")).andExpect(status().isOk());
        trocar(daMesa(lanterna), ana, "{}").andExpect(jsonPath("$[0].mudancas", hasSize(0)));

        trocar("/api/conteudos/" + lanterna, pedro, LANTERNA.replace("\"Lanterna\"", "\"Farol\"")
                .replace("1 }", "2, \"descricao\": \"Cega.\" }")).andExpect(status().isOk());

        String lista = "/api/campanhas/" + campanha + "/conteudos";
        buscar(lista, ana).andExpect(jsonPath("$[0].situacao").value("APROVADO"))
                .andExpect(jsonPath("$[0].mudancas", hasSize(2)))
                .andExpect(jsonPath("$[0].mudancas[?(@.campo == 'Nome')].antes").value("Lanterna"))
                .andExpect(jsonPath("$[0].mudancas[?(@.campo == 'Nome')].depois").value("Farol"))
                .andExpect(jsonPath("$[0].mudancas[?(@.campo == 'Descrição')].depois").value("Cega."));
        ve(bia, lanterna, true); // nada trava

        trocar(daMesa(lanterna), ana, "{}").andExpect(jsonPath("$[0].mudancas", hasSize(0)));
        buscar(lista, ana).andExpect(jsonPath("$[0].mudancas", hasSize(0)));
    }

    @Test
    void desfazerAEdicaoTiraOAvisoEOQueEDoMestreNaoAvisa() throws Exception {
        long lanterna = criar(pedro, "ITEM", LANTERNA);
        pedir(pedro, lanterna);
        trocar(daMesa(lanterna), ana, "{}").andExpect(status().isOk());
        trocar("/api/conteudos/" + lanterna, pedro, LANTERNA.replace("1 }", "9 }")).andExpect(status().isOk());
        trocar("/api/conteudos/" + lanterna, pedro, LANTERNA).andExpect(status().isOk());
        long daAna = criar(ana, "ITEM", LANTERNA);
        pedir(ana, daAna);
        trocar("/api/conteudos/" + daAna, ana, LANTERNA.replace("1 }", "9 }")).andExpect(status().isOk());

        buscar("/api/campanhas/" + campanha + "/conteudos", ana).andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].mudancas", hasSize(0))).andExpect(jsonPath("$[1].mudancas", hasSize(0)));
    }
}
