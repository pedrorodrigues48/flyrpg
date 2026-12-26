package br.com.flyrpg;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Base dos testes da API: a aplicação inteira, com PostgreSQL de verdade e
 * dados viciados. Todos os testes de API estendem esta classe, então o Spring
 * sobe uma vez só e o mesmo banco serve pra todos (limpo antes de cada teste).
 */
// O nome que cada um põe no próprio .env não entra nos testes
@SpringBootTest(properties = "flyrpg.sistemas.nome-do-op=OP")
@AutoConfigureMockMvc
@Import({BancoDeTeste.class, DadosViciados.Configuracao.class, SenhasRapidas.class, GuardaDoPersonagem.class})
public abstract class ApiTest {

    protected static final String SENHA = "dado-de-vinte";

    @Autowired
    protected MockMvc api;

    @Autowired
    protected JdbcTemplate banco;

    @Autowired
    protected DadosViciados dados;

    @BeforeEach
    void comecarDoZero() {
        dados.esquecer();
        // O SRD entrou quando a API subiu: fica uma cópia fora do "public" para voltar depois da limpeza
        banco.execute("create schema if not exists copia");
        banco.execute("create table if not exists copia.srd as select * from conteudo where origem = 'SRD'");
        List<String> tabelas = banco.queryForList(
                "select tablename from pg_tables where schemaname = 'public' and tablename <> 'flyway_schema_history'",
                String.class);
        if (!tabelas.isEmpty()) {
            banco.execute("truncate " + String.join(", ", tabelas) + " restart identity cascade");
        }
        banco.execute("""
                insert into conteudo (tipo, codigo, nome, origem, fonte, dados, efeitos)
                select tipo, codigo, nome, origem, fonte, dados, efeitos from copia.srd order by id
                """);
    }

    /** Cadastra "nome@flyrpg.dev", faz login e devolve o token pronto pro cabeçalho. */
    protected String novoJogador(String nome) throws Exception {
        String email = nome.toLowerCase() + "@flyrpg.dev";
        enviar(post("/api/contas"), null, """
                { "email": "%s", "senha": "%s", "nome": "%s" }
                """.formatted(email, SENHA, nome))
                .andExpect(status().isCreated());
        String resposta = enviar(post("/api/contas/login"), null, """
                { "email": "%s", "senha": "%s" }
                """.formatted(email, SENHA))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    /** Thorin: Anão da Colina, Guerreiro, Acólito. Atributos finais 15/10/16/8/14/12, PV 14. */
    protected static final String THORIN = """
            { "nome": "Thorin", "raca": "anao-da-colina", "classe": "guerreiro", "antecedente": "acolito",
              "metodo": "VALORES_PADRAO",
              "atributos": { "forca": 15, "destreza": 10, "constituicao": 14,
                             "inteligencia": 8, "sabedoria": 13, "carisma": 12 },
              "periciasDaClasse": ["ATLETISMO", "PERCEPCAO"] }
            """;

    /** Elara: Alta Elfa, Maga, Acólita. Atributos finais 8/16/13/16/12/10, PV 7. */
    protected static final String ELARA = """
            { "nome": "Elara", "raca": "alto-elfo", "classe": "mago", "antecedente": "acolito",
              "metodo": "VALORES_PADRAO",
              "atributos": { "forca": 8, "destreza": 14, "constituicao": 13,
                             "inteligencia": 15, "sabedoria": 12, "carisma": 10 },
              "periciasDaClasse": ["ARCANISMO", "INVESTIGACAO"] }
            """;

    /** Cria o personagem e devolve o id dele. */
    protected long criarPersonagem(String token, String json) throws Exception {
        Integer id = ler(postar("/api/personagens", token, json).andExpect(status().isCreated()), "$.id");
        return id.longValue();
    }

    protected ResultActions postar(String url, String token, String json) throws Exception {
        return enviar(post(url), token, json);
    }

    protected ResultActions trocar(String url, String token, String json) throws Exception {
        return enviar(put(url), token, json);
    }

    protected ResultActions buscar(String url, String token) throws Exception {
        return enviar(get(url), token, null);
    }

    protected ResultActions apagar(String url, String token) throws Exception {
        return enviar(delete(url), token, null);
    }

    /** Lê um valor da resposta, ex.: idDe(resposta, "$.id"). */
    protected static <T> T ler(ResultActions resposta, String caminho) throws Exception {
        return JsonPath.read(resposta.andReturn().getResponse().getContentAsString(), caminho);
    }

    private ResultActions enviar(MockHttpServletRequestBuilder pedido, String token, String json) throws Exception {
        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            pedido.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return api.perform(pedido);
    }
}
