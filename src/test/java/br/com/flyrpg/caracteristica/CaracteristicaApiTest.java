package br.com.flyrpg.caracteristica;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class CaracteristicaApiTest extends ApiTest {

    String pedro;
    long thorin;

    @BeforeEach
    void criarThorin() throws Exception {
        pedro = novoJogador("Pedro");
        thorin = criarPersonagem(pedro, THORIN);
    }

    /** Muda o personagem direto no banco, para não subir nível por nível. */
    private void virar(long id, String classe, int nivel) {
        banco.update("update personagem_dnd5e set classe = ?, nivel = ?, pv_base = ? where personagem_id = ?", classe, nivel, nivel * 6, id);
    }

    private String de(long id, String resto) {
        return "/api/personagens/" + id + resto;
    }

    private ResultActions acao(String qual, String chave) throws Exception {
        return postar(de(thorin, "/caracteristicas/" + qual), pedro, """
                { "chave": "%s" }
                """.formatted(chave));
    }

    private ResultActions escolher(String chave, String opcoes) throws Exception {
        return trocar(de(thorin, "/caracteristicas/escolhas"), pedro, """
                { "chave": "%s", "opcoes": [%s] }
                """.formatted(chave, opcoes));
    }

    private ResultActions subclasse(String codigo) throws Exception {
        return trocar(de(thorin, "/subclasse"), pedro, """
                { "subclasse": "%s" }
                """.formatted(codigo));
    }

    @Test
    void mostraOTextoEOQueFaltaEscolher() throws Exception {
        buscar(de(thorin, "/caracteristicas"), pedro)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classes[0].classe.nome").value("Guerreiro"))
                .andExpect(jsonPath("$.classes[0].escolherSubclasse").value(false))
                .andExpect(jsonPath("$.classes[0].caracteristicas[*].nome", hasItem("Retomar o Fôlego")))
                .andExpect(jsonPath("$.classes[0].caracteristicas[0].descricao").isNotEmpty())
                .andExpect(jsonPath("$.pendencias", hasSize(1)))
                .andExpect(jsonPath("$.pendencias[0]").value("Estilo de Luta: falta escolher 1"))
                .andExpect(jsonPath("$.foraDaConta", hasSize(0)));
    }

    @Test
    void oUsoAcabaEVoltaNoDescansoCurto() throws Exception {
        acao("usar", "guerreiro/retomar-o-folego").andExpect(status().isOk());
        acao("usar", "guerreiro/retomar-o-folego").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]", containsString("não sobrou nenhum uso")));
        postar(de(thorin, "/descansos/curto"), pedro, "{ \"dados\": 0 }").andExpect(status().isOk());
        acao("usar", "guerreiro/retomar-o-folego").andExpect(status().isOk());
        acao("devolver", "guerreiro/retomar-o-folego").andExpect(status().isOk())
                .andExpect(jsonPath("$..contadores[?(@.chave=='guerreiro/retomar-o-folego')].restantes", hasItem(1)));
    }

    @Test
    void aFuriaMudaODanoEAcabaQuandoCai() throws Exception {
        virar(thorin, "barbaro", 1);
        postar(de(thorin, "/inventario/itens"), pedro, "{ \"codigo\": \"clava\", \"quantidade\": 1 }");
        acao("usar", "barbaro/furia").andExpect(status().isOk());
        buscar(de(thorin, "/ficha"), pedro).andExpect(jsonPath("$.ficha.resistencias", hasItem("CONCUSSAO")));
        buscar(de(thorin, "/ataques"), pedro).andExpect(jsonPath("$.ataques[0].formas[0].dano", containsString("+4")));

        postar(de(thorin, "/estado/dano"), pedro, "{ \"valor\": 200 }").andExpect(status().isOk());
        buscar(de(thorin, "/ficha"), pedro).andExpect(jsonPath("$.ficha.resistencias", hasSize(0)));
        assertThat(banco.queryForObject("select gastos from uso_de_caracteristica", Integer.class)).isEqualTo(1);
    }

    @Test
    void escolherAEspecializacaoMudaAFicha() throws Exception {
        virar(thorin, "ladino", 1);
        escolher("ladino/especializacao", "\"ATLETISMO\", \"ARCANISMO\"").andExpect(status().isUnprocessableContent());
        escolher("ladino/especializacao", "\"ATLETISMO\", \"PERCEPCAO\"").andExpect(status().isOk())
                .andExpect(jsonPath("$.pendencias", hasSize(0)));
        buscar(de(thorin, "/ficha"), pedro).andExpect(jsonPath("$.ficha.pericias.ATLETISMO.especialista").value(true))
                .andExpect(jsonPath("$.ficha.pericias.ATLETISMO.valor").value(6));
        buscar(de(thorin, "/caracteristicas/opcoes?chave=ladino/especializacao"), pedro)
                .andExpect(jsonPath("$.opcoes[?(@.codigo=='ARCANISMO')].motivo",
                        hasItem("A especialização pede proficiência em Arcanismo")));
    }

    @Test
    void escolheASubclasseNoNivelCertoEDaClasseCerta() throws Exception {
        subclasse("campeao").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Guerreiro escolhe a subclasse no 3º nível"));
        virar(thorin, "guerreiro", 3);
        subclasse("ladrao").andExpect(status().isUnprocessableContent());
        subclasse("nao-existe").andExpect(status().isNotFound());
        subclasse("campeao").andExpect(status().isOk())
                .andExpect(jsonPath("$.classes[0].subclasse.nome").value("Campeão"))
                .andExpect(jsonPath("$.classes[0].caracteristicas[*].nome", hasItem("Crítico Aprimorado")));
        buscar(de(thorin, "/ataques"), pedro).andExpect(jsonPath("$.ataques[0].criticoEm").value(19));
        virar(thorin, "guerreiro", 6);
        buscar(de(thorin, "/ficha"), pedro)
                .andExpect(jsonPath("$.proximoNivel.ganhos", hasItem("Atleta Notável")))
                .andExpect(jsonPath("$.proximoNivel.ganhos", not(hasItem(containsString("Característica do")))));
    }

    @Test
    void personagemAntigoAbreComOsMesmosNumerosEEAvisado() throws Exception {
        virar(thorin, "barbaro", 5);
        banco.update("update personagem_dnd5e set caracteristicas_na_conta = false where personagem_id = ?", thorin);

        buscar(de(thorin, "/ficha"), pedro).andExpect(jsonPath("$.ficha.deslocamento").value(25));
        buscar(de(thorin, "/caracteristicas"), pedro)
                .andExpect(jsonPath("$.pendencias", hasItem("Escolha: Caminho Primitivo")))
                .andExpect(jsonPath("$.foraDaConta[0]").value("Movimento Rápido"));
        // Escolher a subclasse não aplica o resto sozinho
        subclasse("caminho-do-berserker").andExpect(status().isOk());
        buscar(de(thorin, "/ficha"), pedro).andExpect(jsonPath("$.ficha.deslocamento").value(25));

        postar(de(thorin, "/caracteristicas/aplicar"), pedro, "{}").andExpect(jsonPath("$.foraDaConta", hasSize(0)));
        buscar(de(thorin, "/ficha"), pedro).andExpect(jsonPath("$.ficha.deslocamento").value(35));
    }

    @Test
    void quemNaoTinhaNadaForaDaContaPassaAReceberAoSubir() throws Exception {
        virar(thorin, "barbaro", 4);
        banco.update("update personagem_dnd5e set caracteristicas_na_conta = false where personagem_id = ?", thorin);
        postar(de(thorin, "/subir-de-nivel"), pedro, "{ \"metodoDePv\": \"MEDIA\" }").andExpect(status().isOk());
        buscar(de(thorin, "/ficha"), pedro).andExpect(jsonPath("$.ficha.deslocamento").value(35));
    }

    @Test
    void osPvDaLinhagemDraconicaEntramNaHoraENaSubida() throws Exception {
        virar(thorin, "feiticeiro", 2);
        int antes = ler(buscar(de(thorin, "/ficha"), pedro), "$.ficha.pvMaximo");
        subclasse("linhagem-draconica").andExpect(status().isOk());
        assertThat(this.<Integer>ficha("$.ficha.pvMaximo")).isEqualTo(antes + 2);
        // d6: 4 de média, +3 de CON, +1 do anão, +1 da linhagem
        postar(de(thorin, "/subir-de-nivel"), pedro, "{ \"metodoDePv\": \"MEDIA\" }")
                .andExpect(jsonPath("$.pvGanhos").value(9));
        assertThat(this.<Integer>ficha("$.ficha.pvMaximo")).isEqualTo(antes + 2 + 9);
    }

    private <T> T ficha(String caminho) throws Exception {
        return ler(buscar(de(thorin, "/ficha"), pedro), caminho);
    }

    @Test
    void oAtaqueFurtivoEntraQuandoMarcadoEDobraNoCritico() throws Exception {
        virar(thorin, "ladino", 3);
        postar(de(thorin, "/inventario/itens"), pedro, "{ \"codigo\": \"adaga\", \"quantidade\": 1 }");
        postar(de(thorin, "/inventario/itens"), pedro, "{ \"codigo\": \"clava\", \"quantidade\": 1 }");
        buscar(de(thorin, "/ataques"), pedro)
                .andExpect(jsonPath("$.ataques[?(@.codigo=='adaga')].extras[0].dados", hasItem("2d6")))
                .andExpect(jsonPath("$.ataques[?(@.codigo=='clava')].extras[0]", hasSize(0)));

        String furtivo = "{ \"extras\": [\"ladino/ataque-furtivo\"] }";
        dados.proximos(20, 1, 2, 3, 4, 5, 6);
        postar(de(thorin, "/ataques/adaga/rolagens"), pedro, furtivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.critico").value(true))
                .andExpect(jsonPath("$.extras[0].nome").value("Ataque Furtivo"))
                .andExpect(jsonPath("$.extras[0].total").value(18))
                .andExpect(jsonPath("$.extras[0].tipo").value("PERFURANTE"))
                .andExpect(jsonPath("$.soma").value(1 + 2 + 2 + 18));
        postar(de(thorin, "/ataques/clava/rolagens"), pedro, furtivo).andExpect(status().isUnprocessableContent());
    }

    @Test
    void oCampeaoFazCriticoCom19() throws Exception {
        virar(thorin, "guerreiro", 3);
        subclasse("campeao");
        dados.proximos(19);
        postar(de(thorin, "/ataques/desarmado/rolagens"), pedro, "{}").andExpect(jsonPath("$.critico").value(true));
        dados.proximos(18);
        postar(de(thorin, "/ataques/desarmado/rolagens"), pedro, "{}").andExpect(jsonPath("$.critico").value(false));
    }

    @Test
    void asMagiasDoDominioFicamSemprePreparadasSemContarNoLimite() throws Exception {
        virar(thorin, "clerigo", 1);
        int limite = ler(buscar(de(thorin, "/magias"), pedro), "$.limiteDeMagias");
        subclasse("dominio-da-vida").andExpect(status().isOk());
        buscar(de(thorin, "/magias"), pedro)
                .andExpect(jsonPath("$.limiteDeMagias").value(limite))
                .andExpect(jsonPath("$.sempre[*].codigo", hasItem("bencao")))
                .andExpect(jsonPath("$.sempre", hasSize(2)));
        postar(de(thorin, "/magias/conjuracoes"), pedro, "{ \"magia\": \"bencao\", \"circulo\": 1 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.circuloGasto").value(1));
    }

    @Test
    void oBruxoConjuraAVontadeEOArcanoGastaOUso() throws Exception {
        virar(thorin, "bruxo", 11);
        escolher("bruxo/invocacoes-misticas", "\"armadura-das-sombras\"").andExpect(status().isOk());
        escolher("bruxo/arcano-mistico", "\"circulo-da-morte\"").andExpect(status().isOk());
        for (int i = 0; i < 4; i++) {
            postar(de(thorin, "/magias/conjuracoes"), pedro, "{ \"magia\": \"armadura-arcana\", \"circulo\": 0 }")
                    .andExpect(status().isOk()).andExpect(jsonPath("$.circuloGasto").value(0));
        }
        String arcano = "{ \"magia\": \"circulo-da-morte\", \"circulo\": 0 }";
        postar(de(thorin, "/magias/conjuracoes"), pedro, arcano).andExpect(status().isOk())
                .andExpect(jsonPath("$.rolada.golpes[0].valores[0].total").isNumber());
        postar(de(thorin, "/magias/conjuracoes"), pedro, arcano).andExpect(status().isUnprocessableContent());
        postar(de(thorin, "/descansos/longo"), pedro, "{}").andExpect(status().isOk());
        postar(de(thorin, "/magias/conjuracoes"), pedro, arcano).andExpect(status().isOk());
    }

    @Test
    void oInferoAumentaAListaDoBruxo() throws Exception {
        virar(thorin, "bruxo", 5);
        String escolha = "{ \"truques\": [], \"magias\": [\"bola-de-fogo\"] }";
        trocar(de(thorin, "/magias"), pedro, escolha).andExpect(status().isUnprocessableContent());
        subclasse("o-infero");
        trocar(de(thorin, "/magias"), pedro, escolha).andExpect(status().isOk())
                .andExpect(jsonPath("$.naLista", hasItem("bola-de-fogo")))
                .andExpect(jsonPath("$.sempre", hasSize(0)));
    }

    @Test
    void segredosMagicosTrazemMagiaDeOutraClasseNoLimite() throws Exception {
        virar(thorin, "bardo", 10);
        int limite = ler(buscar(de(thorin, "/magias"), pedro), "$.limiteDeMagias");
        buscar(de(thorin, "/caracteristicas/opcoes?chave=bardo/segredos-magicos"), pedro)
                .andExpect(jsonPath("$.opcoes[*].codigo", hasItem("bola-de-fogo")))
                .andExpect(jsonPath("$.opcoes[*].codigo", not(hasItem("desejo"))));
        escolher("bardo/segredos-magicos", "\"bola-de-fogo\", \"revivificar\"").andExpect(status().isOk())
                .andExpect(jsonPath("$..escolhidas[*].nome", hasItem("Bola de Fogo")));
        buscar(de(thorin, "/magias"), pedro).andExpect(jsonPath("$.limiteDeMagias").value(limite - 2))
                .andExpect(jsonPath("$.sempre", hasSize(2)));
    }

    @Test
    void oPersonagemDosOutrosNaoAbreNemMuda() throws Exception {
        String ana = novoJogador("Ana");
        buscar(de(thorin, "/caracteristicas"), ana).andExpect(status().isForbidden());
        trocar(de(thorin, "/subclasse"), ana, "{ \"subclasse\": \"campeao\" }").andExpect(status().isForbidden());
        postar(de(thorin, "/caracteristicas/usar"), ana, "{ \"chave\": \"guerreiro/retomar-o-folego\" }")
                .andExpect(status().isForbidden());
        postar(de(thorin, "/caracteristicas/aplicar"), ana, "{}").andExpect(status().isForbidden());
        buscar(de(thorin, "/caracteristicas/opcoes?chave=guerreiro/estilo-de-luta"), ana).andExpect(status().isForbidden());
    }

    // ---------- Subclasse criada por alguém ----------

    private static final String SENTINELA = """
            { "nome": "Sentinela", "dados": { "classe": "guerreiro", "descricao": "Guarda de portão.",
              "caracteristicas": [
                { "nome": "Muralha", "nivel": 3, "descricao": "Sempre alerta.",
                  "efeitos": [ { "nivel": 3, "efeitos": [ { "tipo": "CA", "valor": 1 } ] } ],
                  "usos": { "faixas": { "3": 2 }, "descanso": "CURTO" } } ] %s } }
            """;

    private long criarSentinela(String token) throws Exception {
        return ((Integer) ler(postar("/api/conteudos?tipo=SUBCLASSE", token, SENTINELA.formatted(""))
                .andExpect(status().isCreated()), "$.id")).longValue();
    }

    @Test
    void aSubclassePropriaFuncionaENinguemMaisVe() throws Exception {
        virar(thorin, "guerreiro", 3);
        int ca = ficha("$.ficha.classeDeArmadura");
        long id = criarSentinela(pedro);
        subclasse("proprio-sentinela").andExpect(status().isOk());
        assertThat(this.<Integer>ficha("$.ficha.classeDeArmadura")).isEqualTo(ca + 1);
        acao("usar", "proprio-sentinela/proprio-muralha").andExpect(status().isOk());

        String ana = novoJogador("Ana");
        buscar("/api/conteudos/" + id, ana).andExpect(status().isNotFound());
        long dela = criarPersonagem(ana, THORIN);
        virar(dela, "guerreiro", 3);
        trocar(de(dela, "/subclasse"), ana, "{ \"subclasse\": \"proprio-sentinela\" }").andExpect(status().isNotFound());
    }

    @Test
    void apagarASubclasseNaoQuebraQuemUsa() throws Exception {
        virar(thorin, "guerreiro", 3);
        long id = criarSentinela(pedro);
        subclasse("proprio-sentinela");
        int ca = ficha("$.ficha.classeDeArmadura");
        apagar("/api/conteudos/" + id, pedro).andExpect(status().isNoContent());
        assertThat(this.<Integer>ficha("$.ficha.classeDeArmadura")).isEqualTo(ca);
        buscar(de(thorin, "/caracteristicas"), pedro)
                .andExpect(jsonPath("$.classes[0].subclasse.nome").value("Sentinela"));
    }

    @Test
    void naoDaParaLerAMagiaPrivadaDeOutraPessoaPelaSubclasse() throws Exception {
        String ana = novoJogador("Ana");
        postar("/api/conteudos?tipo=MAGIA", ana, """
                { "nome": "Segredo", "dados": { "circulo": 1, "escola": "EVOCACAO", "classes": ["mago"], "tempo": "1 ação",
                  "alcance": "Toque", "duracao": "Instantânea", "componentes": "V", "descricao": "Só da Ana." } }
                """).andExpect(status().isCreated());
        postar("/api/conteudos?tipo=SUBCLASSE", pedro, SENTINELA.formatted(", \"magias\": { \"3\": [\"proprio-segredo\"] }"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Magia não existe: proprio-segredo"));
    }

    @Test
    void aSubclasseErradaEhRecusadaEmPortugues() throws Exception {
        postar("/api/conteudos?tipo=SUBCLASSE", pedro, "{ \"nome\": \"Vazia\", \"dados\": { \"classe\": \"ninja\" } }")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItem("Escolha a classe")));
    }
}
