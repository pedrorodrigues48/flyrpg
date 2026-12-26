package br.com.flyrpg.conta;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Tudo o que o FlyRPG guarda sobre a pessoa, num arquivo só. Cada parte é uma consulta que só acha o que é dela;
 * o banco já devolve cada linha em JSON. O MeusDadosApiTest acusa uma tabela nova que ficar de fora.
 */
@Service
public class MeusDadosService {

    private static final String AVISO = "Só o que é seu: nada de outros jogadores. A senha não vai, nem a versão embaralhada dela."
            + " As imagens dos mapas e dos handouts também ficam de fora; os retratos vão em base64.";

    private static final String DOS_MEUS_PERSONAGENS =
            " x where personagem_id in (select id from personagem where dono_id = :eu)";
    private static final String DAS_CAMPANHAS_QUE_MESTRO =
            " x where campanha_id in (select campanha_id from membro_campanha where usuario_id = :eu and papel = 'MESTRE')";

    private static final Map<String, String> PARTES = partes();

    private static Map<String, String> partes() {
        Map<String, String> partes = new LinkedHashMap<>();
        // As colunas da conta vão pelo nome: "todas" incluiria o hash da senha
        partes.put("conta", "select to_jsonb(x) from (select email, nome, criado_em from usuario where id = :eu) x");
        partes.put("personagens", "select to_jsonb(x) - 'dono_id' from personagem x where dono_id = :eu order by id");
        for (String tabela : List.of("personagem_dnd5e", "personagem_op", "classe_do_personagem", "pericia_do_personagem", "talento_do_personagem",
                "idioma_do_personagem", "ferramenta_do_personagem", "escolha_do_personagem", "uso_de_caracteristica",
                "nivel_desfazivel", "item_inventario", "magia_do_personagem", "espaco_de_magia_usado", "condicao_ativa",
                "anotacao")) {
            partes.put(tabela, "select to_jsonb(x) from " + tabela + DOS_MEUS_PERSONAGENS);
        }
        partes.put("retrato", "select jsonb_build_object('personagem_id', personagem_id, 'tipo', tipo,"
                + " 'imagem', translate(encode(imagem, 'base64'), E'\\n', '')) from retrato" + DOS_MEUS_PERSONAGENS);
        partes.put("rolagem", "select to_jsonb(x) - 'usuario_id' from rolagem x where usuario_id = :eu order by id");
        partes.put("rolagem_de_atributos", "select to_jsonb(x) - 'usuario_id' from rolagem_de_atributos x where usuario_id = :eu order by id");
        partes.put("conteudo", "select to_jsonb(x) - 'dono_id' from conteudo x where dono_id = :eu order by id");
        partes.put("tabela_aleatoria", "select to_jsonb(x) - 'usuario_id' from tabela_aleatoria x where usuario_id = :eu order by id");
        partes.put("membro_campanha", "select jsonb_build_object('campanha', c.nome, 'papel', m.papel, 'entrou_em', m.entrou_em)"
                + " from membro_campanha m join campanha c on c.id = m.campanha_id where m.usuario_id = :eu order by m.id");
        partes.put("chat_mensagem", "select to_jsonb(x) - 'usuario_id' from chat_mensagem x where usuario_id = :eu order by id");
        partes.put("disponibilidade", "select to_jsonb(x) - 'usuario_id' from disponibilidade x where usuario_id = :eu order by id");

        // O que ela escreveu como mestre
        partes.put("campanha", "select to_jsonb(x) from campanha x where id in (select campanha_id from membro_campanha"
                + " where usuario_id = :eu and papel = 'MESTRE') order by id");
        for (String tabela : List.of("sessao", "wiki_entrada", "handout", "encontro", "calendario", "calendario_nota", "loja")) {
            partes.put(tabela, "select to_jsonb(x) from " + tabela + DAS_CAMPANHAS_QUE_MESTRO);
        }
        partes.put("encontro_criatura", "select to_jsonb(x) from encontro_criatura x where encontro_id in (select id from encontro"
                + DAS_CAMPANHAS_QUE_MESTRO + ")");
        partes.put("loja_item", "select to_jsonb(x) from loja_item x where loja_id in (select id from loja"
                + DAS_CAMPANHAS_QUE_MESTRO + ")");
        return partes;
    }

    private final JdbcClient banco;
    private final JsonMapper json;

    public MeusDadosService(JdbcClient banco, JsonMapper json) {
        this.banco = banco;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> juntar(long usuarioId) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("aviso", AVISO);
        PARTES.forEach((nome, sql) -> dados.put(nome, banco.sql(sql).param("eu", usuarioId)
                .query((linha, n) -> ler(linha.getString(1))).list()));
        return dados;
    }

    private JsonNode ler(String texto) {
        return json.readTree(texto);
    }
}
