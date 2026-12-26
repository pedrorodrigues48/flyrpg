package br.com.flyrpg.campanha;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O Escudo do Mestre e a ficha em leitura. */
class EscudoApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String bia;
    private long campanha;
    private long thorin;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = ((Integer) ler(criada, "$.id")).longValue();
        String codigo = ler(criada, "$.codigoDeConvite");
        thorin = criarPersonagem(pedro, THORIN);
        long elara = criarPersonagem(bia, ELARA);
        postar("/api/convites/" + codigo, pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isOk());
        postar("/api/convites/" + codigo, bia, "{ \"personagemId\": " + elara + " }").andExpect(status().isOk());
    }

    @Test
    void oMestreVeOsNumerosDoGrupo() throws Exception {
        postar("/api/personagens/" + thorin + "/estado/dano", pedro, "{ \"valor\": 9 }").andExpect(status().isOk());
        postar("/api/personagens/" + thorin + "/estado/condicoes", pedro, "{ \"condicao\": \"ENVENENADO\" }")
                .andExpect(status().isOk());

        buscar("/api/campanhas/" + campanha + "/escudo", mestre)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.length()").value(2))
                .andExpect(jsonPath("$.grupo[0].nome").value("Thorin"))
                .andExpect(jsonPath("$.grupo[0].jogador").value("Pedro"))
                .andExpect(jsonPath("$.grupo[0].pvAtual").value(5))
                .andExpect(jsonPath("$.grupo[0].pvMaximo").value(14))
                .andExpect(jsonPath("$.grupo[0].classeDeArmadura").value(10))
                .andExpect(jsonPath("$.grupo[0].percepcaoPassiva").value(14))
                .andExpect(jsonPath("$.grupo[0].cdDeMagia").doesNotExist())
                .andExpect(jsonPath("$.grupo[0].condicoes[0]").value("Envenenado"));
    }

    @Test
    void aCdDeMagiaVemSoParaQuemConjura() throws Exception {
        // Maga nível 1: 8 + proficiência 2 + modificador de Inteligência 3
        buscar("/api/campanhas/" + campanha + "/escudo", mestre)
                .andExpect(jsonPath("$.grupo[1].nome").value("Elara"))
                .andExpect(jsonPath("$.grupo[1].cdDeMagia").value(13));
    }

    @Test
    void jogadorNaoAbreOEscudoNemAFichaDosOutros() throws Exception {
        buscar("/api/campanhas/" + campanha + "/escudo", pedro).andExpect(status().isForbidden());
        buscar("/api/campanhas/" + campanha + "/membros/" + membroDe(1) + "/ficha", pedro)
                .andExpect(status().isForbidden());
    }

    @Test
    void oMestreAbreAFichaEmLeitura() throws Exception {
        buscar("/api/campanhas/" + campanha + "/membros/" + membroDe(0) + "/ficha", mestre)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personagem.nome").value("Thorin"))
                .andExpect(jsonPath("$.ficha.classeDeArmadura").value(10));
    }

    @Test
    void oMestreVeQuemUsaConteudoQueEleNaoAprovouENadaTrava() throws Exception {
        String escudo = "/api/campanhas/" + campanha + "/escudo";
        buscar(escudo, mestre).andExpect(jsonPath("$.grupo[0].semAprovacao.length()").value(0));

        String anel = """
                { "nome": "Anel do Cais", "dados": {}, "efeitos": [{ "tipo": "CA", "valor": 1 }] }""";
        int id = ler(postar("/api/conteudos?tipo=ITEM", pedro, anel).andExpect(status().isCreated()), "$.id");
        postar("/api/conteudos?tipo=ITEM", pedro, "{ \"nome\": \"Carta\", \"dados\": {} }").andExpect(status().isCreated());
        String itens = "/api/personagens/" + thorin + "/inventario/itens";
        postar(itens, pedro, "{ \"codigo\": \"proprio-anel-do-cais\" }").andExpect(status().is2xxSuccessful());
        postar(itens, pedro, "{ \"codigo\": \"proprio-carta\" }").andExpect(status().is2xxSuccessful());

        // A carta não muda nada no jogo, então não aparece
        buscar(escudo, mestre).andExpect(jsonPath("$.grupo[0].semAprovacao.length()").value(1))
                .andExpect(jsonPath("$.grupo[0].semAprovacao[0].nome").value("Anel do Cais"))
                .andExpect(jsonPath("$.grupo[0].semAprovacao[0].tipo").value("ITEM"))
                .andExpect(jsonPath("$.grupo[0].semAprovacao[0].pendente").value(false))
                .andExpect(jsonPath("$.grupo[1].semAprovacao.length()").value(0));

        trocar("/api/conteudos/" + id + "/campanhas/" + campanha, pedro, "{}").andExpect(status().isOk());
        buscar(escudo, mestre).andExpect(jsonPath("$.grupo[0].semAprovacao[0].pendente").value(true));
        trocar("/api/campanhas/" + campanha + "/conteudos/" + id, mestre, "{}").andExpect(status().isOk());
        buscar(escudo, mestre).andExpect(jsonPath("$.grupo[0].semAprovacao.length()").value(0));
    }

    private int membroDe(int posicaoEntreOsJogadores) throws Exception {
        return ler(buscar("/api/campanhas/" + campanha, mestre), "$.membros[" + (posicaoEntreOsJogadores + 1) + "].id");
    }
}
