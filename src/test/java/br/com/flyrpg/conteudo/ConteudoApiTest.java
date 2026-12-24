package br.com.flyrpg.conteudo;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Criar, ver, editar e apagar conteúdo, e quem pode ver o quê. */
class ConteudoApiTest extends ApiTest {

    private static final String ITENS = "/api/conteudos?tipo=ITEM";
    private static final String LANTERNA = """
            { "nome": "Lanterna do Faroleiro", "fonte": "Caderno da mesa, p. 3",
              "dados": { "pesoEmQuilos": 1, "preco": { "quantidade": 5, "moeda": "PO" } } }
            """;
    private static final String MONSTRO = """
            { "nome": "Sapo de Brasa", "tamanho": "Pequeno", "tipo": "Elemental", "classeDeArmadura": 12, "pv": 9,
              "deslocamento": 20, "forca": 8, "destreza": 12, "constituicao": 10, "inteligencia": 3,
              "sabedoria": 8, "carisma": 5, "nd": "1/4", "acoes": "Língua. +3 para acertar." }
            """;

    private static final String SAPO = """
            { "nome": "Sapo do Pedro", "dados": { "tamanho": "Pequeno", "tipo": "Fera", "classeDeArmadura": 11, "pv": 5,
              "deslocamento": 20, "atributos": { "forca": 8, "destreza": 12, "constituicao": 10, "inteligencia": 3,
              "sabedoria": 8, "carisma": 5 }, "nd": "0" } }
            """;

    private String ana;
    private String pedro;
    private long campanha;

    @BeforeEach
    void umaMesaEUmEstranho() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", ana, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = id(criada);
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
    }

    private static long id(ResultActions resposta) throws Exception {
        return ((Integer) ler(resposta, "$.id")).longValue();
    }

    private long criarLanterna(String token) throws Exception {
        return id(postar(ITENS, token, LANTERNA).andExpect(status().isCreated()));
    }

    /** Liberar pelas telas chega depois; a regra de quem vê já vale. */
    private void liberar(long conteudo, String situacao) {
        banco.update("insert into conteudo_na_campanha (conteudo_id, campanha_id, situacao) values (?, ?, ?)",
                conteudo, campanha, situacao);
    }

    @Nested
    class CriarEEditar {

        @Test
        void oQueEuCrioApareceNaMesmaListaDoSrd() throws Exception {
            criarLanterna(pedro);

            buscar(ITENS, pedro).andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.nome == 'Lanterna do Faroleiro')].origem").value("MEU"))
                    .andExpect(jsonPath("$[?(@.nome == 'Lanterna do Faroleiro')].fonte").value("Caderno da mesa, p. 3"))
                    .andExpect(jsonPath("$[?(@.codigo == 'tocha')].origem").value("SRD"))
                    .andExpect(jsonPath("$[?(@.codigo == 'tocha')].fonte").value("SRD 5.1"));
        }

        @Test
        void oPesoVaiParaLibrasEVoltaNasDuasUnidades() throws Exception {
            postar(ITENS, pedro, LANTERNA)
                    .andExpect(jsonPath("$.dados.pesoEmLibras").value(2.0))
                    .andExpect(jsonPath("$.dados.pesoEmQuilos").value(1.0))
                    .andExpect(jsonPath("$.dados.categoria").value("PROPRIO"))
                    .andExpect(jsonPath("$.dados.preco.moeda").value("PO"));
        }

        @Test
        void editarMudaOsDadosEMantemOCodigo() throws Exception {
            long id = criarLanterna(pedro);

            trocar("/api/conteudos/" + id, pedro, LANTERNA.replace("Lanterna do Faroleiro", "Farol de Bolso"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Farol de Bolso"))
                    .andExpect(jsonPath("$.codigo").value("proprio-lanterna-do-faroleiro"));
        }

        @Test
        void osEfeitosDaListaFechadaVaoEVoltam() throws Exception {
            String comEfeito = LANTERNA.replace("\"dados\"",
                    "\"efeitos\": [{ \"tipo\": \"CA\", \"valor\": 1 }], \"dados\"");

            postar(ITENS, pedro, comEfeito).andExpect(status().isCreated())
                    .andExpect(jsonPath("$.efeitos[0].tipo").value("CA"))
                    .andExpect(jsonPath("$.efeitos[0].valor").value(1));
            postar(ITENS, pedro, comEfeito.replace("\"valor\": 1", "\"valor\": 99"))
                    .andExpect(status().isUnprocessableContent());
            postar(ITENS, pedro, comEfeito.replace("\"CA\"", "\"SORTE\"")).andExpect(status().isBadRequest());
        }

        @Test
        void recusaComUmaExplicacaoOQueNaoServe() throws Exception {
            postar(ITENS, pedro, "{ \"nome\": \" \", \"dados\": {} }").andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.nome").value("Dê um nome"));
            postar(ITENS, pedro, "{ \"nome\": \"Pedra\", \"dados\": { \"pesoEmLibras\": -1 } }")
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Peso não pode ser negativo: item"));
            postar(ITENS, pedro, "{ \"nome\": \"Pedra\", \"dados\": { \"pesoEmLibras\": \"muito\" } }")
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("O campo \"pesoEmLibras\" está num formato inválido"));
            postar("/api/conteudos?tipo=MONSTRO", pedro, "{ \"nome\": \"Vazio\", \"dados\": {} }")
                    .andExpect(status().isUnprocessableContent());
            postar("/api/conteudos?tipo=RACA", pedro, "{ \"nome\": \"Povo do Sal\", \"dados\": {} }")
                    .andExpect(status().isUnprocessableContent());
        }
    }

    @Nested
    class QuemVe {

        @Test
        void quemNaoEDonoNemDaCampanhaRecebe404EmTudo() throws Exception {
            long id = criarLanterna(ana);
            String url = "/api/conteudos/" + id;

            buscar(url, pedro).andExpect(status().isNotFound());
            trocar(url, pedro, LANTERNA).andExpect(status().isNotFound());
            apagar(url, pedro).andExpect(status().isNotFound());
            buscar(ITENS, pedro).andExpect(jsonPath("$[*].id", not(hasItem((int) id))));
            buscar(url, ana).andExpect(status().isOk());
        }

        @Test
        void semLoginNaoVeNada() throws Exception {
            buscar(ITENS, null).andExpect(status().isUnauthorized());
        }

        @Test
        void oCodigoDeOutraPessoaNaoServeNoInventario() throws Exception {
            criarLanterna(ana);
            long thorin = criarPersonagem(pedro, THORIN);

            postar("/api/personagens/" + thorin + "/inventario/itens", pedro,
                    "{ \"codigo\": \"proprio-lanterna-do-faroleiro\" }").andExpect(status().isUnprocessableContent());
        }

        @Test
        void aprovadoNaCampanhaAMesaVeMasSoODonoMuda() throws Exception {
            long id = criarLanterna(ana);
            liberar(id, "APROVADO");

            buscar("/api/conteudos/" + id, pedro).andExpect(status().isOk())
                    .andExpect(jsonPath("$.origem").value("CAMPANHA"));
            trocar("/api/conteudos/" + id, pedro, LANTERNA).andExpect(status().isForbidden());
            apagar("/api/conteudos/" + id, pedro).andExpect(status().isForbidden());
            buscar("/api/conteudos/" + id, novoJogador("Caio")).andExpect(status().isNotFound());
        }

        @Test
        void pendenteNaCampanhaAMesaAindaNaoVe() throws Exception {
            long id = criarLanterna(ana);
            liberar(id, "PENDENTE");

            buscar("/api/conteudos/" + id, pedro).andExpect(status().isNotFound());
        }

        @Test
        void oMonstroDaCampanhaEhSegredoDoMestre() throws Exception {
            long id = id(postar("/api/campanhas/" + campanha + "/monstros", ana, MONSTRO)
                    .andExpect(status().isCreated()));

            buscar("/api/conteudos/" + id, pedro).andExpect(status().isNotFound());
            buscar("/api/conteudos?tipo=MONSTRO", pedro).andExpect(jsonPath("$[*].id", not(hasItem((int) id))));
            buscar("/api/conteudos/" + id, ana).andExpect(jsonPath("$.dados.xp").value(50));
        }

        @Test
        void oBestiarioDizDeQuemEhCadaMonstro() throws Exception {
            long doPedro = id(postar("/api/conteudos?tipo=MONSTRO", pedro, SAPO).andExpect(status().isCreated()));
            liberar(doPedro, "APROVADO");
            postar("/api/campanhas/" + campanha + "/monstros", ana, MONSTRO).andExpect(jsonPath("$.origem").value("MEU"));

            buscar("/api/campanhas/" + campanha + "/monstros", ana)
                    .andExpect(jsonPath("$[?(@.nome == 'Sapo do Pedro')].origem").value("CAMPANHA"))
                    .andExpect(jsonPath("$[?(@.nome == 'Sapo de Brasa')].origem").value("MEU"));
            trocar("/api/campanhas/" + campanha + "/monstros/" + doPedro, ana, MONSTRO).andExpect(status().isForbidden());
        }

        @Test
        void oSrdNaoSeEditaNemSeApaga() throws Exception {
            long tocha = banco.queryForObject("select id from conteudo where codigo = 'tocha'", Long.class);

            trocar("/api/conteudos/" + tocha, pedro, LANTERNA).andExpect(status().isForbidden());
            apagar("/api/conteudos/" + tocha, pedro).andExpect(status().isForbidden());
        }

        @Test
        void duasPessoasPodemUsarOMesmoNome() throws Exception {
            criarLanterna(ana);
            long doPedro = criarLanterna(pedro);

            buscar("/api/conteudos/" + doPedro, pedro).andExpect(jsonPath("$.nome").value("Lanterna do Faroleiro"));
        }
    }

    @Nested
    class NadaQuebra {

        @Test
        void oItemApagadoContinuaNoInventarioDeQuemJaTem() throws Exception {
            long id = criarLanterna(pedro);
            long thorin = criarPersonagem(pedro, THORIN);
            String inventario = "/api/personagens/" + thorin + "/inventario";
            postar(inventario + "/itens", pedro, "{ \"codigo\": \"proprio-lanterna-do-faroleiro\", \"quantidade\": 2 }")
                    .andExpect(status().isOk());

            apagar("/api/conteudos/" + id, pedro).andExpect(status().isNoContent());

            buscar("/api/conteudos/" + id, pedro).andExpect(status().isNotFound());
            buscar(inventario, pedro).andExpect(status().isOk())
                    .andExpect(jsonPath("$.itens[0].nome").value("Lanterna do Faroleiro"))
                    .andExpect(jsonPath("$.peso.valor").value(2.0));
            apagar(inventario + "/itens/proprio-lanterna-do-faroleiro", pedro).andExpect(status().isOk())
                    .andExpect(jsonPath("$.itens[0].quantidade").value(1));
            buscar("/api/personagens/" + thorin + "/ficha", pedro).andExpect(status().isOk());
        }

        @Test
        void oMonstroApagadoContinuaNoEncontroSalvoENoCombate() throws Exception {
            String daCampanha = "/api/campanhas/" + campanha;
            long monstro = id(postar(daCampanha + "/monstros", ana, MONSTRO));
            String emboscada = "{ \"nome\": \"Brasas\", \"criaturas\": [{ \"monstroId\": " + monstro + ", \"quantidade\": 2 }] }";
            long encontro = id(postar(daCampanha + "/encontros", ana, emboscada).andExpect(status().isCreated()));

            apagar(daCampanha + "/monstros/" + monstro, ana).andExpect(status().isNoContent());

            buscar(daCampanha + "/encontros", ana).andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].criaturas[0].nome").value("Sapo de Brasa"));
            trocar(daCampanha + "/encontros/" + encontro, ana, emboscada.replace("Brasas", "Mais brasas"))
                    .andExpect(status().isOk());
            postar(daCampanha + "/combate", ana, "{ \"encontroId\": " + encontro + ", \"incluirGrupo\": false }")
                    .andExpect(jsonPath("$.combatentes.length()").value(2));
            // Num encontro novo, não entra mais
            postar(daCampanha + "/encontros", ana, emboscada).andExpect(status().isNotFound());
        }

        @Test
        void aCampanhaApagadaNaoLevaOConteudoDoDono() throws Exception {
            long id = criarLanterna(ana);
            liberar(id, "APROVADO");

            apagar("/api/campanhas/" + campanha, ana).andExpect(status().isNoContent());

            buscar("/api/conteudos/" + id, ana).andExpect(status().isOk());
            buscar("/api/conteudos/" + id, pedro).andExpect(status().isNotFound());
        }
    }

    @Nested
    class NoInventario {

        private String inventario;

        @BeforeEach
        void thorin() throws Exception {
            inventario = "/api/personagens/" + criarPersonagem(pedro, THORIN) + "/inventario";
        }

        @Test
        void compraOItemProprioPeloPrecoDele() throws Exception {
            criarLanterna(pedro);
            trocar(inventario + "/moedas", pedro, "{ \"pc\": 0, \"pp\": 0, \"pe\": 0, \"po\": 12, \"pl\": 0 }");

            postar(inventario + "/compras", pedro, "{ \"codigo\": \"proprio-lanterna-do-faroleiro\", \"quantidade\": 2 }")
                    .andExpect(status().isOk()).andExpect(jsonPath("$.bolsa.po").value(2));
        }

        @Test
        void oItemInventadoNaHoraFicaGuardadoParaUsarDeNovo() throws Exception {
            postar(inventario + "/itens-proprios", pedro, "{ \"nome\": \"Mapa do tesouro\", \"peso\": 1 }")
                    .andExpect(status().isOk());

            buscar(ITENS, pedro).andExpect(jsonPath("$[?(@.nome == 'Mapa do tesouro')].origem").value("MEU"));
        }

        @Test
        void oMestreEntregaUmItemQueSoEleVe() throws Exception {
            criarLanterna(ana);
            long thorin = Long.parseLong(inventario.split("/")[3]);
            trocar("/api/campanhas/" + campanha + "/personagem", pedro, "{ \"personagemId\": " + thorin + " }")
                    .andExpect(status().isOk());
            long membro = banco.queryForObject("select id from membro_campanha where papel = 'JOGADOR'", Long.class);

            postar("/api/campanhas/" + campanha + "/tesouros", ana, """
                    { "descricao": "Baú", "entregas": [{ "membroId": %d,
                      "itens": [{ "codigo": "proprio-lanterna-do-faroleiro", "quantidade": 1 }] }] }
                    """.formatted(membro)).andExpect(status().is2xxSuccessful());

            buscar(inventario, pedro).andExpect(jsonPath("$.itens[0].nome").value("Lanterna do Faroleiro"));
        }
    }
}
