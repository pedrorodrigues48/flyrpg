package br.com.flyrpg.nivel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Multiclasse, talentos, XP, inspiração, idiomas e desfazer o nível, pela API. */
class MulticlasseApiTest extends ApiTest {

    String pedro;
    long elara;

    @BeforeEach
    void criarElara() throws Exception {
        pedro = novoJogador("Pedro");
        elara = criarPersonagem(pedro, ELARA);
        // Atributos que servem para todas as classes
        banco.update("update personagem_dnd5e set forca = 14, carisma = 14, sabedoria = 14 where personagem_id = ?", elara);
    }

    private String de(String resto) {
        return "/api/personagens/" + elara + resto;
    }

    private ResultActions subir(String resto) throws Exception {
        return postar(de("/subir-de-nivel"), pedro, "{ \"metodoDePv\": \"MEDIA\"" + resto + " }");
    }

    private void subirAte(int nivel, String resto) throws Exception {
        for (int i = 1; i < nivel; i++) {
            subir(resto).andExpect(status().isOk());
        }
    }

    private static String classe(String codigo) {
        return ", \"classe\": \"" + codigo + "\"";
    }

    // ---------- Classes ----------

    @Test
    void entrarEmOutraClasseMudaAFichaInteira() throws Exception {
        subir(classe("guerreiro")).andExpect(status().isOk())
                .andExpect(jsonPath("$.personagem.nomeDasClasses").value("Mago 1 / Guerreiro 1"))
                .andExpect(jsonPath("$.personagem.classes[1].codigo").value("guerreiro"))
                .andExpect(jsonPath("$.pvDoDado").value(6))
                .andExpect(jsonPath("$.ganhos", hasItem("Estilo de Luta")));

        buscar(de("/ficha"), pedro).andExpect(jsonPath("$.ficha.nivel").value(2))
                .andExpect(jsonPath("$.ficha.salvaguardas.FORCA.proficiente").value(false));
        buscar(de("/estado"), pedro).andExpect(jsonPath("$.dadosDeVida[*].faces", hasItem(10)))
                .andExpect(jsonPath("$.dadosDeVida[*].faces", hasItem(6)));
        buscar(de("/caracteristicas"), pedro)
                .andExpect(jsonPath("$.classes[*].classe.nome", hasItem("Guerreiro")));
    }

    @Test
    void asOpcoesDizemPorQueNaoPode() throws Exception {
        banco.update("update personagem_dnd5e set forca = 8 where personagem_id = ?", elara);

        buscar(de("/nivel"), pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.opcoes", hasSize(12)))
                .andExpect(jsonPath("$.opcoes[0].codigo").value("mago"))
                .andExpect(jsonPath("$.opcoes[0].nivelNaClasse").value(2))
                .andExpect(jsonPath("$.opcoes[?(@.codigo=='barbaro')].motivos[0]", hasItem("Bárbaro pede FOR 13")))
                .andExpect(jsonPath("$.opcoes[?(@.codigo=='ladino')].periciasAEscolher", hasItem(1)));
        subir(classe("barbaro")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Bárbaro pede FOR 13"));
    }

    @Test
    void cadaClasseTemASubclasseDela() throws Exception {
        subirAte(2, "");
        subirAte(4, classe("guerreiro"));
        trocar(de("/subclasse"), pedro, "{ \"subclasse\": \"escola-de-evocacao\" }").andExpect(status().isOk());
        trocar(de("/subclasse"), pedro, "{ \"subclasse\": \"campeao\" }").andExpect(status().isOk())
                .andExpect(jsonPath("$.classes[0].subclasse.codigo").value("escola-de-evocacao"))
                .andExpect(jsonPath("$.classes[1].subclasse.codigo").value("campeao"));
        trocar(de("/subclasse"), pedro, "{ \"subclasse\": \"ladrao\" }").andExpect(status().isUnprocessableContent());
    }

    // ---------- Magias ----------

    @Test
    void cadaClasseTemAPropriaListaDeMagias() throws Exception {
        subir(classe("clerigo")).andExpect(status().isOk());

        trocar(de("/magias?classe=clerigo"), pedro, """
                { "truques": ["luz"], "magias": ["curar-ferimentos"] }
                """).andExpect(status().isOk())
                .andExpect(jsonPath("$.classe").value("clerigo"))
                .andExpect(jsonPath("$.classes", hasSize(2)))
                .andExpect(jsonPath("$.espacos[0].maximo").value(3));
        trocar(de("/magias"), pedro, """
                { "truques": ["luz"], "magias": ["misseis-magicos"] }
                """).andExpect(status().isOk()).andExpect(jsonPath("$.classe").value("mago"));

        buscar(de("/magias?classe=clerigo"), pedro)
                .andExpect(jsonPath("$.magias[*].codigo", hasItem("curar-ferimentos")))
                .andExpect(jsonPath("$.truques[*].codigo", hasItem("luz")));
        buscar(de("/magias?classe=barbaro"), pedro).andExpect(status().isUnprocessableContent());
    }

    @Test
    void oBruxoComOutraClasseGastaOEspacoQueEscolher() throws Exception {
        subir(classe("bruxo")).andExpect(status().isOk());
        trocar(de("/magias"), pedro, "{ \"truques\": [], \"magias\": [\"misseis-magicos\"] }").andExpect(status().isOk())
                .andExpect(jsonPath("$.pacto.maximo").value(1))
                .andExpect(jsonPath("$.circuloMaximo").value(1));

        postar(de("/magias/conjuracoes"), pedro, "{ \"magia\": \"misseis-magicos\", \"circulo\": 1, \"dePacto\": true }")
                .andExpect(status().isOk());
        buscar(de("/magias"), pedro).andExpect(jsonPath("$.pacto.disponiveis").value(0))
                .andExpect(jsonPath("$.espacos[0].disponiveis").value(2));
        postar(de("/magias/conjuracoes"), pedro, "{ \"magia\": \"misseis-magicos\", \"circulo\": 1, \"dePacto\": true }")
                .andExpect(status().isUnprocessableContent());

        // Descanso curto só devolve os de pacto
        postar(de("/magias/conjuracoes"), pedro, "{ \"magia\": \"misseis-magicos\", \"circulo\": 1 }").andExpect(status().isOk());
        postar(de("/descansos/curto"), pedro, "{ \"dados\": 0 }").andExpect(status().isOk());
        buscar(de("/magias"), pedro).andExpect(jsonPath("$.pacto.disponiveis").value(1))
                .andExpect(jsonPath("$.espacos[0].disponiveis").value(1));
    }

    @Test
    void oDescansoCurtoEscolheOTamanhoDoDado() throws Exception {
        subir(classe("guerreiro"));
        postar(de("/estado/dano"), pedro, "{ \"valor\": 5 }");
        dados.proximos(2);

        postar(de("/descansos/curto"), pedro, "{ \"porTamanho\": { \"6\": 1 } }").andExpect(status().isOk())
                .andExpect(jsonPath("$.estado.dadosDeVida[?(@.faces==6)].disponiveis", hasItem(0)))
                .andExpect(jsonPath("$.estado.dadosDeVida[?(@.faces==10)].disponiveis", hasItem(1)));
    }

    // ---------- Talentos ----------

    private static final String ROBUSTO = """
            { "nome": "Casca Grossa", "dados": { "descricao": "Você aguenta mais." },
              "efeitos": [ { "tipo": "PV_POR_NIVEL", "valor": 2 } ] }
            """;

    @Test
    void oTalentoProprioEntraNosNumerosEContinuaDepoisDeApagado() throws Exception {
        Integer id = ler(postar("/api/conteudos?tipo=TALENTO", pedro, ROBUSTO).andExpect(status().isCreated()), "$.id");
        subirAte(3, "");
        subir("").andExpect(status().isUnprocessableContent());

        // 4 da média + 1 de CON, e 2 por nível em 4 níveis
        subir(", \"talento\": \"proprio-casca-grossa\"").andExpect(status().isOk())
                .andExpect(jsonPath("$.pvGanhos").value(13));
        buscar(de("/caracteristicas"), pedro).andExpect(jsonPath("$.talentos[0].nome").value("Casca Grossa"));
        Integer pv = ler(buscar(de("/ficha"), pedro), "$.ficha.pvMaximo");

        apagar("/api/conteudos/" + id, pedro).andExpect(status().isNoContent());
        buscar(de("/ficha"), pedro).andExpect(jsonPath("$.ficha.pvMaximo").value(pv));
    }

    @Test
    void oTalentoDeOutraPessoaNaoExiste() throws Exception {
        String ana = novoJogador("Ana");
        postar("/api/conteudos?tipo=TALENTO", ana, ROBUSTO).andExpect(status().isCreated());
        subirAte(3, "");

        subir(", \"talento\": \"proprio-casca-grossa\"").andExpect(status().isNotFound());
        buscar("/api/conteudos?tipo=TALENTO", pedro).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].dados.preRequisitos").value("FOR 13"));
        subir(", \"talento\": \"agarrador\"").andExpect(status().isOk());
    }

    @Test
    void oTalentoErradoERecusado() throws Exception {
        postar("/api/conteudos?tipo=TALENTO", pedro, """
                { "nome": "Ruim", "dados": { "ativavel": true, "minimos": { "FORCA": 40 } } }
                """).andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.erros", hasSize(2)));
    }

    // ---------- Desfazer ----------

    @Test
    void desfazerVoltaExatamenteAoQueEra() throws Exception {
        trocar(de("/magias"), pedro, "{ \"truques\": [\"luz\"], \"magias\": [\"misseis-magicos\"] }");
        subirAte(3, "");
        String fichaAntes = buscar(de("/ficha"), pedro).andReturn().getResponse().getContentAsString();

        subir(", \"aumento\": { \"CONSTITUICAO\": 1, \"INTELIGENCIA\": 1 }").andExpect(status().isOk());
        trocar(de("/subclasse"), pedro, "{ \"subclasse\": \"escola-de-evocacao\" }").andExpect(status().isOk());
        trocar(de("/magias"), pedro, "{ \"truques\": [], \"magias\": [\"sono\"] }").andExpect(status().isOk());

        postar(de("/desfazer-nivel"), pedro, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.nivel").value(3)).andExpect(jsonPath("$.podeDesfazer").value(true));
        assertThat(buscar(de("/ficha"), pedro).andReturn().getResponse().getContentAsString()).isEqualTo(fichaAntes);
        buscar(de("/magias"), pedro).andExpect(jsonPath("$.magias[*].codigo", hasItem("misseis-magicos")))
                .andExpect(jsonPath("$.magias", hasSize(1))).andExpect(jsonPath("$.truques", hasSize(1)));
    }

    @Test
    void desfazerTiraAClasseQueEntrou() throws Exception {
        subir(classe("ladino") + ", \"pericias\": [\"FURTIVIDADE\"]").andExpect(status().isOk());

        postar(de("/desfazer-nivel"), pedro, "{}").andExpect(status().isOk());

        buscar(de(""), pedro).andExpect(jsonPath("$.nomeDasClasses").value("Mago"))
                .andExpect(jsonPath("$.classes", hasSize(1)));
        buscar(de("/ficha"), pedro).andExpect(jsonPath("$.ficha.pericias.FURTIVIDADE.proficiente").value(false));
        postar(de("/desfazer-nivel"), pedro, "{}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Já está no nível 1"));
    }

    @Test
    void desfazerNaoDerrubaQuemEstaDePe() throws Exception {
        subir("");
        postar(de("/estado/dano"), pedro, "{ \"valor\": 10 }");

        postar(de("/desfazer-nivel"), pedro, "{}").andExpect(status().isOk());

        buscar(de("/estado"), pedro).andExpect(jsonPath("$.pv.atual").value(1)).andExpect(jsonPath("$.pv.caido").value(false));
    }

    @Test
    void nivelDeAntesDoFlyRpgGuardarNaoDaParaDesfazer() throws Exception {
        banco.update("update personagem_dnd5e set nivel = 5 where personagem_id = ?", elara);

        postar(de("/desfazer-nivel"), pedro, "{}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]", containsString("não dá para desfazer")));
        postar(de("/desfazer-nivel"), novoJogador("Ana"), "{}").andExpect(status().isForbidden());
    }

    // ---------- XP, inspiração, idiomas ----------

    @Test
    void noAvancoPorXpASubidaEsperaAExperiencia() throws Exception {
        postar(de("/xp"), pedro, "{ \"quantidade\": 100 }").andExpect(status().isUnprocessableContent());
        trocar(de("/avanco"), pedro, "{ \"avanco\": \"XP\" }").andExpect(status().isOk())
                .andExpect(jsonPath("$.podeSubir").value(false)).andExpect(jsonPath("$.xpDoProximo").value(300));
        postar(de("/xp"), pedro, "{ \"quantidade\": 299 }").andExpect(jsonPath("$.podeSubir").value(false));
        subir("").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("O nível 2 pede 300 XP, e você tem 299"));
        postar(de("/xp"), pedro, "{ \"quantidade\": 1 }").andExpect(jsonPath("$.podeSubir").value(true));
        subir("").andExpect(status().isOk());
        postar(de("/xp"), pedro, "{ \"quantidade\": -5000 }").andExpect(jsonPath("$.xp").value(0));
    }

    @Test
    void quemTrocaParaXpNoMeioComecaComODoNivel() throws Exception {
        subirAte(3, "");
        trocar(de("/avanco"), pedro, "{ \"avanco\": \"XP\" }").andExpect(jsonPath("$.xp").value(900));
    }

    @Test
    void aInspiracaoLigaEDesliga() throws Exception {
        buscar(de("/estado"), pedro).andExpect(jsonPath("$.inspiracao").value(false));
        trocar(de("/estado/inspiracao"), pedro, "{ \"tem\": true }").andExpect(jsonPath("$.inspiracao").value(true));
        trocar(de("/estado/inspiracao"), pedro, "{ \"tem\": false }").andExpect(jsonPath("$.inspiracao").value(false));
    }

    @Test
    void osIdiomasEAsFerramentasTemOsDaRacaEOsEscolhidos() throws Exception {
        buscar(de("/saberes"), pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.idiomas[*].nome", hasItem("Élfico")))
                .andExpect(jsonPath("$.idiomasFaltando").value(3));

        trocar(de("/saberes"), pedro, """
                { "idiomas": ["orc", "Língua dos Sinais", "comum"], "ferramentas": ["lira"] }
                """).andExpect(status().isOk())
                .andExpect(jsonPath("$.idiomas[*].nome", hasItem("Língua dos Sinais")))
                .andExpect(jsonPath("$.idiomas", hasSize(4)))
                .andExpect(jsonPath("$.idiomasFaltando").value(1))
                // Lira com Carisma: +2 do atributo e +2 de proficiência
                .andExpect(jsonPath("$.ferramentas[0].testes.CARISMA").value(4));
        trocar(de("/saberes"), pedro, "{ \"idiomas\": [\" \"], \"ferramentas\": [] }")
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void oLadinoDobraAsFerramentasDeLadrao() throws Exception {
        subir(classe("ladino") + ", \"pericias\": [\"FURTIVIDADE\"]").andExpect(status().isOk());
        String chave = "ladino/especializacao";
        buscar(de("/caracteristicas/opcoes?chave=" + chave), pedro)
                .andExpect(jsonPath("$.opcoes[*].codigo", hasItem("ferramentas-de-ladrao")));
        trocar(de("/caracteristicas/escolhas"), pedro, """
                { "chave": "%s", "opcoes": ["FURTIVIDADE", "ferramentas-de-ladrao"] }
                """.formatted(chave)).andExpect(status().isOk());

        // DES 16 (+3) e proficiência 2 em dobro
        buscar(de("/saberes"), pedro).andExpect(jsonPath("$.ferramentas[0].especialista").value(true))
                .andExpect(jsonPath("$.ferramentas[0].testes.DESTREZA").value(7));
    }
}
