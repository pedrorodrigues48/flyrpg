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
@SpringBootTest
@AutoConfigureMockMvc
@Import({BancoDeTeste.class, DadosViciados.Configuracao.class})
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
        List<String> tabelas = banco.queryForList(
                "select tablename from pg_tables where schemaname = 'public' and tablename <> 'flyway_schema_history'",
                String.class);
        if (!tabelas.isEmpty()) {
            banco.execute("truncate " + String.join(", ", tabelas) + " restart identity cascade");
        }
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
